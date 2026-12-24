package com.jatin.codereview.service;

import com.jatin.codereview.client.LlmClient;
import com.jatin.codereview.entity.CodeSubmission;
import com.jatin.codereview.entity.ReviewFinding;
import com.jatin.codereview.entity.SourceFile;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class AiReviewService {

    private final LlmClient llmClient;

    public AiReviewService(LlmClient llmClient) {
        this.llmClient = llmClient;
    }

    public List<ReviewFinding> review(CodeSubmission submission, List<SourceFile> files) {
        List<ReviewFinding> findings = new ArrayList<>();
        for (SourceFile file : files) {
            findings.addAll(llmClient.analyzeCode(submission, file));
        }
        return findings;
    }
}
