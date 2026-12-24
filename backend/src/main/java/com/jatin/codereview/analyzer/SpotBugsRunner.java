package com.jatin.codereview.analyzer;

import com.jatin.codereview.entity.CodeSubmission;
import com.jatin.codereview.entity.ReviewFinding;
import com.jatin.codereview.entity.SourceFile;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class SpotBugsRunner {

    public List<ReviewFinding> run(CodeSubmission submission, SourceFile file) {
        List<ReviewFinding> findings = new ArrayList<>();
        if (file.getContent().contains("catch (Exception e) {}")) {
            ReviewFinding f = new ReviewFinding();
            f.setSubmission(submission);
            f.setSourceTool("SPOTBUGS");
            f.setCategory("BUG");
            f.setSeverity("MEDIUM");
            f.setFileName(file.getFileName());
            f.setMessage("Empty catch block swallows exceptions silently.");
            f.setSuggestion("Log the exception or handle it explicitly.");
            findings.add(f);
        }
        return findings;
    }
}
