package com.mateus.spring_ai_agent.exceptions;

public class InterviewNotFoundException extends RuntimeException {

    public InterviewNotFoundException(String interviewId) {
        super("Interview not found: " + interviewId);
    }
    
}
