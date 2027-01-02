package com.example.multiagent.controller;

import com.example.multiagent.model.PipelineResult;
import com.example.multiagent.service.SpecOrchestrator;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/specs")
public class SpecController {
    private final SpecOrchestrator orchestrator;

    public SpecController(SpecOrchestrator orchestrator) {
        this.orchestrator = orchestrator;
    }

    @PostMapping
    public PipelineResult generateSpec(@RequestBody String idea) {
        return orchestrator.runWorkflow(idea);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handlePolicyViolation(RuntimeException ex) {
        if (ex.getMessage() != null && ex.getMessage().toLowerCase().contains("policy")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body("Blocked by OPA Rego policy: " + ex.getMessage());
        }
        throw ex;
    }

}
