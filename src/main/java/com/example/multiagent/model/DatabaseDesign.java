package com.example.multiagent.model;

import java.util.List;

public record DatabaseDesign(String engineChoice, List<String> tables, List<String> indexes) {}

