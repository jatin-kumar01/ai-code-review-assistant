package com.jatin.codereview.controller;

import com.jatin.codereview.dto.FindingDto;
import com.jatin.codereview.dto.ReportSummaryDto;
import com.jatin.codereview.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReviewReportController {

    private final ReportService reportService;

    public ReviewReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping
    public ResponseEntity<List<ReportSummaryDto>> getMyReports(Authentication authentication) {
        return ResponseEntity.ok(reportService.getUserReports(authentication.getName()));
    }

    @GetMapping("/{submissionId}")
    public ResponseEntity<ReportSummaryDto> getReportSummary(
            @PathVariable Long submissionId,
            Authentication authentication) {
        return ResponseEntity.ok(reportService.getReportSummary(submissionId, authentication.getName()));
    }

    @GetMapping("/{submissionId}/findings")
    public ResponseEntity<List<FindingDto>> getFindings(
            @PathVariable Long submissionId,
            Authentication authentication) {
        return ResponseEntity.ok(reportService.getFindings(submissionId, authentication.getName()));
    }
}
