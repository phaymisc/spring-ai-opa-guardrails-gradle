package com.example.multiagent.model;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import java.util.List;

public record ArchitectureSpec(
    @JsonPropertyDescription("High-level summary of the proposed architecture")
    String summary,

    @JsonPropertyDescription("List of REST endpoints, e.g., 'POST /api/v1/webhooks'")
    List<String> endpoints,

    @JsonPropertyDescription("2 to 3 concrete engineering trade-offs, such as latency vs. consistency or operational complexity")
    List<String> tradeOffs
) {}
