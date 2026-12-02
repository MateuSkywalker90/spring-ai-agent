package com.mateus.spring_ai_agent.services;

import java.util.List;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.mateus.spring_ai_agent.ai.InterviewAi;
import com.mateus.spring_ai_agent.dto.AnswerHistory;
import com.mateus.spring_ai_agent.dto.Evaluation;
import com.mateus.spring_ai_agent.dto.FinalReport;
import com.mateus.spring_ai_agent.dto.InterviewDetails;
import com.mateus.spring_ai_agent.dto.Question;
import com.mateus.spring_ai_agent.dto.StartInterviewRequest;
import com.mateus.spring_ai_agent.dto.StartInterviewResponse;
import com.mateus.spring_ai_agent.entities.Interview;
import com.mateus.spring_ai_agent.entities.InterviewAnswer;
import com.mateus.spring_ai_agent.rag.QuestionBankService;
import com.mateus.spring_ai_agent.repositories.InterviewAnswerRepository;
import com.mateus.spring_ai_agent.repositories.InterviewRepository;

@Service
public class InterviewService {

        private static final Logger log = LoggerFactory.getLogger(InterviewService.class);

        private final InterviewAi interviewAi;
        private final InterviewRepository interviewRepository;
        private final InterviewAnswerRepository answerRepository;
        private final QuestionBankService questionBankService;

        public InterviewService(InterviewAi interviewAi,
                        InterviewRepository interviewRepository,
                        InterviewAnswerRepository answerRepository,
                        QuestionBankService questionBankService) {
                this.interviewAi = interviewAi;
                this.interviewRepository = interviewRepository;
                this.answerRepository = answerRepository;
                this.questionBankService = questionBankService;
        }

        public StartInterviewResponse start(StartInterviewRequest request) {
                String interviewId = UUID.randomUUID().toString();
                String topics = String.join(", ", request.topics());

                List<String> bankQuestions = questionBankService.findQuestions(request.topics(), 2);
                log.info("Bank questions found: {}", bankQuestions.size());

                Question firstQuestion = interviewAi.askFirstQuestion(interviewId, request.level(), request.topics(),
                                bankQuestions);

                Interview interview = new Interview(interviewId, request.level(), topics);
                interview.moveToNextQuestion(firstQuestion.question());
                interviewRepository.save(interview);

                return new StartInterviewResponse(interviewId, firstQuestion.question());
        }

        public Evaluation answer(String interviewId, String answer) {
                Interview interview = findInterviewById(interviewId);
                if (interview.isFinished()) {
                        throw new ResponseStatusException(HttpStatus.CONFLICT, "Interview is already finished.");
                }

                String referenceAnswer = questionBankService
                                .findReferenceAnswer(interview.getCurrentQuestion())
                                .orElse("");
                log.info("Reference answer found: {}", !referenceAnswer.isEmpty());

                Evaluation evaluation = interviewAi.evaluate(interviewId, answer, referenceAnswer);

                answerRepository.save(new InterviewAnswer(
                                interview,
                                interview.getCurrentQuestion(),
                                answer,
                                evaluation.score(),
                                evaluation.feedback(),
                                evaluation.idealAnswer()));
                interview.moveToNextQuestion(evaluation.nextQuestion());
                interviewRepository.save(interview);

                return evaluation;
        }

        public FinalReport report(String interviewId) {
                Interview interview = findInterviewById(interviewId);

                FinalReport report = interviewAi.createReport(interviewId);

                interview.finish();
                interviewRepository.save(interview);

                return report;
        }

        public InterviewDetails details(String interviewId) {
                Interview interview = findInterviewById(interviewId);

                List<AnswerHistory> answers = answerRepository
                                .findByInterviewIdOrderByIdAsc(interviewId)
                                .stream()
                                .map(a -> new AnswerHistory(
                                                a.getQuestion(),
                                                a.getAnswer(),
                                                a.getScore(),
                                                a.getFeedback(),
                                                a.getIdealAnswer(),
                                                a.getAnsweredAt()))
                                .toList();

                double averageScore = answers.stream()
                                .mapToInt(AnswerHistory::score)
                                .average()
                                .orElse(0);

                return new InterviewDetails(
                                interview.getId(),
                                interview.getLevel(),
                                interview.getTopics(),
                                interview.getStatus(),
                                interview.getCreatedAt(),
                                interview.getCurrentQuestion(),
                                averageScore,
                                answers);
        }

        private Interview findInterviewById(String interviewId) {
                return interviewRepository.findById(interviewId)
                                .orElseThrow(
                                                () -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                                                                "Interview not found: " + interviewId));
        }
}
