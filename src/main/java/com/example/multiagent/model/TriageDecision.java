package com.example.multiagent.model;

public record TriageDecision(boolean isValidRequest, String category, String reason) {}

