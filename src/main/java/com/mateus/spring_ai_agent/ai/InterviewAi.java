package com.mateus.spring_ai_agent.ai;

import java.util.List;

import com.mateus.spring_ai_agent.dto.Evaluation;
import com.mateus.spring_ai_agent.dto.FinalReport;
import com.mateus.spring_ai_agent.dto.Question;

public interface InterviewAi {
    
    Question askFirstQuestion(String interviewId, String level, List<String> topics, List<String> bankQuestions);

    Evaluation evaluate(String interviewId, String answer, String referenceAnswer);

    FinalReport createReport(String interviewId);
}
