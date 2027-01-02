package com.example.multiagent.model;

import java.util.List;

public record SecurityReview(String authMechanism, List<String> threats, List<String> mitigations) {}

