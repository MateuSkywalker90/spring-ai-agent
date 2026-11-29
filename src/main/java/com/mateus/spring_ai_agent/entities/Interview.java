package com.mateus.spring_ai_agent.entities;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;

@Entity 
public class Interview {
    
    @Id 
    private String id;

    private String level;

    private String topics;

    @Enumerated(EnumType.STRING)
    private InterviewStatus status;

    private LocalDateTime createdAt;

    @Column(length = 2000)
    private String currentQuestion;

    protected Interview() {
        // Default constructor for JPA
    }

    public Interview(String id, String level, String topics) {
        this.id = id;
        this.level = level;
        this.topics = topics;
        this.status = InterviewStatus.IN_PROGRESS;
        this.createdAt = LocalDateTime.now();
    }

    public void finish() {
        this.status = InterviewStatus.FINISHED;
    }

    public boolean isFinished() {
        return this.status == InterviewStatus.FINISHED;
    }

    public void moveToNextQuestion(String question) {
        this.currentQuestion = question;
    }

    public String getId() { return id; }
    public String getLevel() { return level; }
    public String getTopics() { return topics; }
    public InterviewStatus getStatus() { return status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getCurrentQuestion() { return currentQuestion; }
}
