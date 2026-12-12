package com.mateus.spring_ai_agent.exceptions;

/**
 * InterviewFinishedException
 */
public class InterviewFinishedException extends RuntimeException {

    public InterviewFinishedException(String interviewId) {
        super("Interview already finished: " + interviewId);
    }

}
