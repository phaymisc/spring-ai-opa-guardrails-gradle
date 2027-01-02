package com.example.multiagent.model;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import java.util.List;

public record UserStories(
    String epicTitle,
    List<String> stories,
    List<String> acceptanceCriteria,

    @JsonPropertyDescription("Engineering checklist required before marking work complete, such as unit tests, logging, and documentation")
    List<String> definitionOfDone
) {}
