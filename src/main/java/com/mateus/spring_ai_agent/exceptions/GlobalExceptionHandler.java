package com.mateus.spring_ai_agent.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice 
public class GlobalExceptionHandler {

    @ExceptionHandler(InterviewNotFoundException.class)
    public ProblemDetail handleNotFound(InterviewNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Interview Not Found");

        return problem;
    }
    
    @ExceptionHandler(InterviewFinishedException.class)
    public ProblemDetail handleFinished(InterviewFinishedException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problem.setTitle("Interview already finished");
        return problem;
    }
}
