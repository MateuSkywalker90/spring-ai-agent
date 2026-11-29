package com.mateus.spring_ai_agent.dto;

import java.time.LocalDateTime;

public record AnswerHistory(
        String question,
        String answer,
        int score,
        String feedback,
        String idealAnswer,
        LocalDateTime answeredAt
) {}
