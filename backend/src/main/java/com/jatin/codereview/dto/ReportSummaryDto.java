package com.jatin.codereview.dto;

import java.time.Instant;

public record ReportSummaryDto(
    Long submissionId,
    String title,
    String status,
    int fileCount,
    int totalFindings,
    int maintainabilityScore,
    Instant createdAt
) {}
