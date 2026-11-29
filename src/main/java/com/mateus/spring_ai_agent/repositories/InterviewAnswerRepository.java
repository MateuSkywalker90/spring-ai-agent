package com.mateus.spring_ai_agent.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mateus.spring_ai_agent.entities.InterviewAnswer;


public interface InterviewAnswerRepository extends JpaRepository<InterviewAnswer, Long> {
    
    List<InterviewAnswer> findByInterviewIdOrderByIdAsc(String interviewId);
}
