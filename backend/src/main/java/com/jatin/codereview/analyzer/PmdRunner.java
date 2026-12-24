package com.jatin.codereview.analyzer;

import com.jatin.codereview.entity.CodeSubmission;
import com.jatin.codereview.entity.ReviewFinding;
import com.jatin.codereview.entity.SourceFile;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class PmdRunner {

    public List<ReviewFinding> run(CodeSubmission submission, SourceFile file) {
        List<ReviewFinding> findings = new ArrayList<>();
        if (file.getContent().contains("System.out.println")) {
            ReviewFinding f = new ReviewFinding();
            f.setSubmission(submission);
            f.setSourceTool("PMD");
            f.setCategory("CODE_SMELL");
            f.setSeverity("LOW");
            f.setFileName(file.getFileName());
            f.setMessage("Avoid using System.out.println in production code.");
            f.setSuggestion("Use a proper logger (e.g., SLF4J).");
            findings.add(f);
        }
        return findings;
    }
}
