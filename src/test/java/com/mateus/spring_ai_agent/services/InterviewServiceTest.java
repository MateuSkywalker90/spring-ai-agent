package com.mateus.spring_ai_agent.services;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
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
}
