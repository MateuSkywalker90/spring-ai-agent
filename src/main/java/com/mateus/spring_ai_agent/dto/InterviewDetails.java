package com.mateus.spring_ai_agent.dto;

import java.time.LocalDateTime;
import java.util.List;

import com.mateus.spring_ai_agent.entities.InterviewStatus;

public record InterviewDetails(
        String id,
        String level,
        String topics,
        InterviewStatus status,
        LocalDateTime createdAt,
        String currentQuestion,
        double averageScore,
        List<AnswerHistory> answers
) {}
