package com.jatin.codereview.analyzer;

import com.jatin.codereview.entity.CodeSubmission;
import com.jatin.codereview.entity.ReviewFinding;
import com.jatin.codereview.entity.SourceFile;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class CheckstyleRunner {

    public List<ReviewFinding> run(CodeSubmission submission, SourceFile file) {
        List<ReviewFinding> findings = new ArrayList<>();
        if (!file.getFileName().endsWith(".java")) {
            return findings;
        }
        String[] lines = file.getContent().split("\\R");
        for (int i = 0; i < lines.length; i++) {
            if (lines[i].length() > 120) {
                ReviewFinding f = new ReviewFinding();
                f.setSubmission(submission);
                f.setSourceTool("CHECKSTYLE");
                f.setCategory("STYLE");
                f.setSeverity("LOW");
                f.setFileName(file.getFileName());
                f.setLineNumber(i + 1);
                f.setMessage("Line exceeds 120 characters.");
                f.setSuggestion("Wrap long lines for better readability.");
                findings.add(f);
            }
        }
        return findings;
    }
}
