package com.jatin.codereview.dto;

public record FindingDto(
    Long id,
    String sourceTool,
    String category,
    String severity,
    String fileName,
    Integer lineNumber,
    String message,
    String suggestion
) {}
