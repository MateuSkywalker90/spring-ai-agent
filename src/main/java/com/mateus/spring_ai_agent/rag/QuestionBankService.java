package com.mateus.spring_ai_agent.rag;

import java.util.List;
import java.util.Optional;

import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

@Service
public class QuestionBankService {

    // Measured with nomic-embed-text: related topics scored 0.53+, unrelated ones 0.50 or less
    private static final double TOPIC_THRESHOLD = 0.52;

    // Measured: the same question rephrased scored 0.76+, different questions 0.55 or less
    private static final double SAME_QUESTION_THRESHOLD = 0.7;

    private final VectorStore vectorStore;

    public QuestionBankService(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    // One search per topic: mixing topics in one query blurs the embedding
    public List<String> findQuestions(List<String> topics, int questionsPerTopic) {
        return topics.stream()
                .flatMap(topic -> vectorStore.similaritySearch(
                                SearchRequest.builder()
                                        .query(topic)
                                        .topK(questionsPerTopic)
                                        .similarityThreshold(TOPIC_THRESHOLD)
                                        .build())
                        .stream())
                .map(document -> (String) document.getMetadata().get("question"))
                .distinct()
                .toList();
    }

    public Optional<String> findReferenceAnswer(String question) {
        if (question == null || question.isBlank()) {
            return Optional.empty();
        }

        return vectorStore.similaritySearch(
                        SearchRequest.builder()
                                .query(question)
                                .topK(1)
                                .similarityThreshold(SAME_QUESTION_THRESHOLD)
                                .build())
                .stream()
                .findFirst()
                .map(document -> (String) document.getMetadata().get("answer"));
    }
}