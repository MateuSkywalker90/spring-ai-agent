package com.mateus.spring_ai_agent.rag;

public record BankQuestion(
        String topic,
        String level,
        String question,
        String answer) {
}
