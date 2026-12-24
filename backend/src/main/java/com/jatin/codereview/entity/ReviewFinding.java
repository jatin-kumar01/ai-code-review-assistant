package com.jatin.codereview.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "review_findings")
public class ReviewFinding {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "submission_id")
    private CodeSubmission submission;

    @Column(nullable = false)
    private String sourceTool; // CHECKSTYLE, PMD, SPOTBUGS, AI

    @Column(nullable = false)
    private String category;   // BUG, CODE_SMELL, SECURITY, PERFORMANCE, STYLE

    @Column(nullable = false)
    private String severity;   // LOW, MEDIUM, HIGH

    @Column(nullable = false)
    private String fileName;

    private Integer lineNumber;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;

    @Column(columnDefinition = "TEXT")
    private String suggestion;

    public Long getId() { return id; }
    public CodeSubmission getSubmission() { return submission; }
    public void setSubmission(CodeSubmission submission) { this.submission = submission; }
    public String getSourceTool() { return sourceTool; }
    public void setSourceTool(String sourceTool) { this.sourceTool = sourceTool; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }
    public String getFileName() { return fileName; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public Integer getLineNumber() { return lineNumber; }
    public void setLineNumber(Integer lineNumber) { this.lineNumber = lineNumber; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public String getSuggestion() { return suggestion; }
    public void setSuggestion(String suggestion) { this.suggestion = suggestion; }
}
