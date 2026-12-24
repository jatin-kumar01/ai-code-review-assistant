package com.jatin.codereview.controller;

import com.jatin.codereview.dto.SubmissionRequest;
import com.jatin.codereview.dto.SubmissionResponse;
import com.jatin.codereview.service.ReviewPipelineService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/submissions")
public class SubmissionController {

    private final ReviewPipelineService reviewPipelineService;

    public SubmissionController(ReviewPipelineService reviewPipelineService) {
        this.reviewPipelineService = reviewPipelineService;
    }

    @PostMapping("/snippet")
    public ResponseEntity<SubmissionResponse> submitSnippet(
            @Valid @RequestBody SubmissionRequest request,
            Authentication authentication) {
        SubmissionResponse response = reviewPipelineService.submitSnippet(authentication.getName(), request);
        return ResponseEntity.accepted().body(response);
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<SubmissionResponse> uploadFileOrZip(
            @RequestParam("title") String title,
            @RequestParam("file") MultipartFile file,
            Authentication authentication) {
        SubmissionResponse response = reviewPipelineService.submitFile(authentication.getName(), title, file);
        return ResponseEntity.accepted().body(response);
    }
}
