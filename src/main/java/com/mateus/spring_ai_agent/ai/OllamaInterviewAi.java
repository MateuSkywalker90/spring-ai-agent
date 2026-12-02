package com.mateus.spring_ai_agent.ai;

import java.util.List;

import org.springframework.ai.chat.client.AdvisorParams;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.stereotype.Component;

import com.mateus.spring_ai_agent.dto.Evaluation;
import com.mateus.spring_ai_agent.dto.FinalReport;
import com.mateus.spring_ai_agent.dto.Question;

@Component
public class OllamaInterviewAi implements InterviewAi {

    private final ChatClient chatClient;

    public OllamaInterviewAi(ChatClient.Builder builder, ChatMemory chatMemory) {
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

    @Override
    public Question askFirstQuestion(String interviewId, String level, List<String> topics,
            List<String> bankQuestions) {
        String bankContext = bankQuestions.isEmpty() ? "" : """
                During this interview, prefer questions from this question bank
                (one at a time, you may rephrase them):
                - %s
                """.formatted(String.join("\n- ", bankQuestions));

        return ask(interviewId, """
                Start a %s level Java interview about these topics: %s.
                %s
                Ask the first question.
                """.formatted(level, String.join(", ", topics), bankContext), Question.class);
    }

    @Override
    public Evaluation evaluate(String interviewId, String answer, String referenceAnswer) {
        String referenceContext = referenceAnswer.isBlank() ? "" : """
                Use this reference answer from the question bank to evaluate my answer:
                %s
                """.formatted(referenceAnswer);

        return ask(interviewId, """
                My answer to your last question: %s
                %s
                Evaluate my answer with a score from 0 to 10, feedback,
                an ideal answer, and then the next question.
                """.formatted(answer, referenceContext), Evaluation.class);
    }

    @Override
    public FinalReport createReport(String interviewId) {
        return ask(interviewId, """
                The interview is over. Do not ask any more questions.
                Based on all my answers in this interview, create a final report with:
                - an overall score from 0 to 10
                - a short summary of my performance
                - my strengths
                - the topics I need to improve
                - specific study recommendations
                """, FinalReport.class);
    }

    private <T> T ask(String interviewId, String prompt, Class<T> responseType) {
        return chatClient.prompt()
                .user(prompt)
                .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, interviewId))
                .advisors(AdvisorParams.ENABLE_NATIVE_STRUCTURED_OUTPUT)
                .call()
                .entity(responseType);
    }
}