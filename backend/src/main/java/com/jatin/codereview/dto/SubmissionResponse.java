package com.jatin.codereview.dto;

import java.time.Instant;

public record SubmissionResponse(
    Long submissionId,
    String title,
    String status,
    Instant createdAt
) {}
