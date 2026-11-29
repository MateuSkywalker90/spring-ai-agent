package com.mateus.spring_ai_agent.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.mateus.spring_ai_agent.entities.Interview;

public interface InterviewRepository extends JpaRepository<Interview, String> {
    
}
