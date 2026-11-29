package com.mateus.spring_ai_agent.entities;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity 
public class InterviewAnswer {

    @Id 
    @GeneratedValue(strategy = jakarta.persistence.GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn (name = "interview_id")
    private Interview interview;

    @Column (length = 2000)
    private String question;

    @Column (length = 2000)
    private String answer;

    private int score;

    @Column (length = 4000)
    private String feedback;

    @Column (length = 4000)
    private String idealAnswer;

    private LocalDateTime answeredAt;

    protected InterviewAnswer() {
        // Default constructor for JPA
    }

    public InterviewAnswer(Interview interview, String question, String answer, int score, String feedback, String idealAnswer) {
        this.interview = interview;
        this.question = question;
        this.answer = answer;
        this.score = score;
        this.feedback = feedback;
        this.idealAnswer = idealAnswer;
        this.answeredAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Interview getInterview() { return interview; }
    public String getQuestion() { return question; }
    public String getAnswer() { return answer; }
    public int getScore() { return score; }
    public String getFeedback() { return feedback; }
    public String getIdealAnswer() { return idealAnswer; }
    public LocalDateTime getAnsweredAt() { return answeredAt; }
}
