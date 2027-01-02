package com.example.multiagent.model;

public record FullSpecReport(
    ArchitectureSpec architecture,
    SecurityReview security,
    DatabaseDesign database
) {}
