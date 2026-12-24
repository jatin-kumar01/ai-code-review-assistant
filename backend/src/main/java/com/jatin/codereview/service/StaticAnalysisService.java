package com.jatin.codereview.service;

import com.jatin.codereview.analyzer.CheckstyleRunner;
import com.jatin.codereview.analyzer.PmdRunner;
import com.jatin.codereview.analyzer.SpotBugsRunner;
import com.jatin.codereview.entity.CodeSubmission;
import com.jatin.codereview.entity.ReviewFinding;
import com.jatin.codereview.entity.SourceFile;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class StaticAnalysisService {

    private final CheckstyleRunner checkstyleRunner;
    private final PmdRunner pmdRunner;
    private final SpotBugsRunner spotBugsRunner;

    public StaticAnalysisService(CheckstyleRunner checkstyleRunner, PmdRunner pmdRunner, SpotBugsRunner spotBugsRunner) {
        this.checkstyleRunner = checkstyleRunner;
        this.pmdRunner = pmdRunner;
        this.spotBugsRunner = spotBugsRunner;
    }

    public List<ReviewFinding> analyze(CodeSubmission submission, List<SourceFile> files) {
        List<ReviewFinding> findings = new ArrayList<>();
        for (SourceFile file : files) {
            findings.addAll(checkstyleRunner.run(submission, file));
            findings.addAll(pmdRunner.run(submission, file));
            findings.addAll(spotBugsRunner.run(submission, file));
        }
        return findings;
    }
}
