package com.mateus.spring_ai_agent.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.mateus.spring_ai_agent.ai.InterviewAi;
import com.mateus.spring_ai_agent.dto.Evaluation;
import com.mateus.spring_ai_agent.entities.Interview;
import com.mateus.spring_ai_agent.rag.QuestionBankService;
import com.mateus.spring_ai_agent.repositories.InterviewAnswerRepository;
import com.mateus.spring_ai_agent.repositories.InterviewRepository;

@ExtendWith(MockitoExtension.class)
class InterviewServiceTest {

    @Mock
    private InterviewAi interviewAi;

    @Mock
    private InterviewRepository interviewRepository;

    @Mock
    private InterviewAnswerRepository answerRepository;

    @Mock
    private QuestionBankService questionBankService;

    @InjectMocks
    private InterviewService interviewService;

    @Test
    void answerReturns404WhenInterviewDoesNotExist() {
        when(interviewRepository.findById("nonexistent-id")).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            interviewService.answer("nonexistent-id", "Some answer");
        });

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void aFinishedInterviewReturns409Status() {
        Interview interview = new Interview("finished-id", "junior", "Collections");
        interview.finish();
        when(interviewRepository.findById("finished-id")).thenReturn(Optional.of(interview));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> {
            interviewService.answer("finished-id", "Some answer");
        });

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
    }

    @Test
    void answerSavesTheNextQuestion() {
        // Arrange
        Interview interview = new Interview("interview-id", "junior", "Collections");
        interview.moveToNextQuestion("What is a HashMap?");
        when(interviewRepository.findById("interview-id")).thenReturn(Optional.of(interview));
        when(questionBankService.findReferenceAnswer("What is a HashMap?")).thenReturn(Optional.empty());
        when(interviewAi.evaluate("interview-id", "A map of keys and values", ""))
                .thenReturn(new Evaluation(7, "Good", "Ideal answer", "What is a TreeMap?"));

        // Act
        Evaluation evaluation = interviewService.answer("interview-id", "A map of keys and values");

        // Assert
        assertEquals(7, evaluation.score());
        assertEquals("What is a TreeMap?", interview.getCurrentQuestion());
        verify(interviewRepository).save(interview);
    }
}
