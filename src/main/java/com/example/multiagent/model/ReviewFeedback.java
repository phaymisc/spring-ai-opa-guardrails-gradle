package com.example.multiagent.model;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import java.util.List;

public record ReviewFeedback(
    @JsonPropertyDescription("True only if the architecture covers all user stories, acceptance criteria, and definition of done")
    boolean approved,

    @JsonPropertyDescription("Specific missing requirements, security gaps, or endpoint issues to fix")
    List<String> issues
) {}
