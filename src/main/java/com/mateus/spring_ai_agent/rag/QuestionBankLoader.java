package com.mateus.spring_ai_agent.rag;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import tools.jackson.databind.ObjectMapper;

@Component
public class QuestionBankLoader implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(QuestionBankLoader.class);

    private final VectorStore vectorStore;
    private final ObjectMapper objectMapper;
    private final Resource questionBank;

    public QuestionBankLoader(
            VectorStore vectorStore,
            ObjectMapper objectMapper,
            @Value("classpath:question-bank.json") Resource questionBank) {
        this.vectorStore = vectorStore;
        this.objectMapper = objectMapper;
        this.questionBank = questionBank;
    }

    @Override
    public void run(ApplicationArguments args) throws IOException {
        try (InputStream input = questionBank.getInputStream()) {
            BankQuestion[] questions = objectMapper.readValue(input, BankQuestion[].class);

            List<Document> documents = Arrays.stream(questions)
                    .map(q -> new Document(
                            """
                                    Topic: %s
                                    Question: %s
                                    Reference answer: %s
                                    """.formatted(q.topic(), q.question(), q.answer()),
                            Map.of("topic", q.topic(),
                                    "level", q.level(),
                                    "question", q.question(),
                                    "answer", q.answer())))
                    .toList();

            vectorStore.add(documents);
            log.info("Question bank loaded: {} questions", documents.size());
        }
    }

}
