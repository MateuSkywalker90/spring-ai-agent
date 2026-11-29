package com.mateus.spring_ai_agent.services;

import java.util.UUID;

import org.springframework.ai.chat.client.AdvisorParams;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.mateus.spring_ai_agent.dto.Evaluation;
import com.mateus.spring_ai_agent.dto.FinalReport;
import com.mateus.spring_ai_agent.dto.Question;
import com.mateus.spring_ai_agent.dto.StartInterviewRequest;
import com.mateus.spring_ai_agent.dto.StartInterviewResponse;
import com.mateus.spring_ai_agent.entities.Interview;
import com.mateus.spring_ai_agent.repositories.InterviewRepository;

@Service 
public class InterviewService {

    private final ChatClient chatClient;
    private final InterviewRepository interviewRepository;

    public InterviewService(ChatClient.Builder builder, ChatMemory chatMemory, InterviewRepository interviewRepository) {
        this.interviewRepository = interviewRepository;
        this.chatClient = builder
                .defaultSystem("""
                        You are a professional Java technical interviewer.
                        - Ask ONE question at a time.
                        - Adapt the questions to the candidate's level and topics.
                        - When evaluating an answer, be fair and honest.
                        """)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .build();     
    }

    public StartInterviewResponse start(StartInterviewRequest request) {
        String interviewId = UUID.randomUUID().toString();
        String topics = String.join(", ", request.topics());

        interviewRepository.save(new Interview(
                interviewId,
                request.level(),
                topics));

        Question firstQuestion = ask(interviewId, 
            """
                Start a %s level Java interview about these topics: %s.
                Ask the first question.
            """.formatted(request.level(), topics),
            Question.class);

        return new StartInterviewResponse(interviewId, firstQuestion.question());
    }

    public Evaluation answer(String interviewId, String answer) {
        Interview interview = findInterviewById(interviewId);
        if (interview.isFinished()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Interview is already finished.");
        }

        return ask(interviewId, 
            """
                My answer to your last question: %s

                Evaluate my answer with a score from 0 to 10, feedback,
                an ideal answer, and then the next question.
            """.formatted(answer), 
            Evaluation.class);
    }

    public FinalReport report(String interviewId) {
        Interview interview = findInterviewById(interviewId);

        FinalReport report = ask(interviewId, 
            """
                The interview is over. Do not ask any more questions.
                Based on all my answers in this interview, create a final report with:
                - an overall score from 0 to 10
                - a short summary of my performance
                - my strengths
                - the topics I need to improve
                - specific study recommendations
            """, 
            FinalReport.class);
       
        interview.finish();
        interviewRepository.save(interview);

        return report;
    }


    private <T> T ask(String interviewId, String prompt, Class<T> responseType) {
        return chatClient.prompt()
                .user(prompt)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, interviewId))
                .advisors(AdvisorParams.ENABLE_NATIVE_STRUCTURED_OUTPUT)
                .call()
                .entity(responseType);
    }

    private Interview findInterviewById(String interviewId) {
        return interviewRepository.findById(interviewId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Interview not found: " + interviewId));
    }
}
