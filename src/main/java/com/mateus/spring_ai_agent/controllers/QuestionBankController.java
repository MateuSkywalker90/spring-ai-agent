package com.mateus.spring_ai_agent.controllers;

import java.util.List;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@Tag(name = "Question Bank", description = "Semantic search over the Java question bank")
@RestController 
@RequestMapping("/question-bank") 
public class QuestionBankController {

    private final VectorStore vectorStore;

    public QuestionBankController(VectorStore vectorStore) {
        this.vectorStore = vectorStore;
    }

    public record SearchResult(String text, Double score, Object topic) {}

    @Operation(summary = "Search questions by meaning")
    @GetMapping("/search")
    public List<SearchResult> search(@RequestParam String param,
                                     @RequestParam (defaultValue = "3") int topK
    ) {
        List<Document> documents = vectorStore.similaritySearch(
            SearchRequest.builder()
                .query(param)
                .topK(topK)
                .build()   
        );

        return documents.stream()
                .map(d -> new SearchResult(
                        d.getText(),
                        d.getScore(),
                        d.getMetadata().get("topic")
                ))
                .toList();
    }
    

}
