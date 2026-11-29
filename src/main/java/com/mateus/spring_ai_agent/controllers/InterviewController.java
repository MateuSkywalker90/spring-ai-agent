package com.mateus.spring_ai_agent.controllers;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mateus.spring_ai_agent.dto.AnswerRequest;
import com.mateus.spring_ai_agent.dto.Evaluation;
import com.mateus.spring_ai_agent.dto.FinalReport;
import com.mateus.spring_ai_agent.dto.InterviewDetails;
import com.mateus.spring_ai_agent.dto.StartInterviewRequest;
import com.mateus.spring_ai_agent.dto.StartInterviewResponse;
import com.mateus.spring_ai_agent.services.InterviewService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@Tag(name = "Interviews", description = "AI-powered Java interview sessions")
@RestController
@RequestMapping("/interviews")
public class InterviewController {

        private final InterviewService interviewService;

        public InterviewController(InterviewService interviewService) {
                this.interviewService = interviewService;
        }

        @Operation(summary = "Start a new interview session", description = "Initiates a new interview session with a unique ID and returns the first question.")
        @PostMapping
        public StartInterviewResponse start(@Valid @RequestBody StartInterviewRequest request) {
                return interviewService.start(request);
        }

        @Operation(summary = "Submit an answer", description = "Submits an answer to the current interview question and returns the evaluation.")
        @PostMapping("/{interviewId}/answers")
        public Evaluation answer(@PathVariable String interviewId,
                        @Valid @RequestBody AnswerRequest request) {
                return interviewService.answer(interviewId, request.answer());
        }

        @Operation(summary = "Get interview report", description = "Retrieves the final report for a completed interview session.")
        @GetMapping("/{interviewId}/report")
        public FinalReport report(@PathVariable String interviewId) {
                return interviewService.report(interviewId);
        }

        @Operation(summary = "Get interview details", description = "Returns the interview with all answers, scores and the average score.")
        @GetMapping("/{interviewId}")
        public InterviewDetails details(@PathVariable String interviewId) {
                return interviewService.details(interviewId);
        }
}
