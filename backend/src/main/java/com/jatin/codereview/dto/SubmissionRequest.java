package com.jatin.codereview.dto;

import jakarta.validation.constraints.NotBlank;

public record SubmissionRequest(
    @NotBlank String title,
    @NotBlank String fileName,
    @NotBlank String code
) {}
