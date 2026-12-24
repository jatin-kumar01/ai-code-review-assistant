//package com.jatin.codereview.service;
//
//import com.jatin.codereview.dto.FindingDto;
//import com.jatin.codereview.dto.ReportSummaryDto;
//import com.jatin.codereview.entity.CodeSubmission;
//import com.jatin.codereview.repository.CodeSubmissionRepository;
//import com.jatin.codereview.repository.ReviewFindingRepository;
//import org.springframework.stereotype.Service;
//
//import java.util.List;
//
//@Service
//@Transactional(readOnly = true)
//public class ReportService {
//
//    private final CodeSubmissionRepository submissionRepository;
//    private final ReviewFindingRepository findingRepository;
//
//    public ReportService(CodeSubmissionRepository submissionRepository, ReviewFindingRepository findingRepository) {
//        this.submissionRepository = submissionRepository;
//        this.findingRepository = findingRepository;
//    }
//
//    public List<ReportSummaryDto> getUserReports(String email) {
//        return submissionRepository.findByUserEmailOrderByCreatedAtDesc(email).stream()
//                .map(this::toSummary)
//                .toList();
//    }
//
//    public ReportSummaryDto getReportSummary(Long submissionId, String email) {
//        CodeSubmission submission = submissionRepository.findByIdAndUserEmail(submissionId, email)
//                .orElseThrow(() -> new IllegalArgumentException("Submission not found."));
//        return toSummary(submission);
//    }
//
//    public List<FindingDto> getFindings(Long submissionId, String email) {
//        CodeSubmission submission = submissionRepository.findByIdAndUserEmail(submissionId, email)
//                .orElseThrow(() -> new IllegalArgumentException("Submission not found."));
//        return findingRepository.findBySubmissionId(submission.getId()).stream()
//                .map(f -> new FindingDto(
//                        f.getId(),
//                        f.getSourceTool(),
//                        f.getCategory(),
//                        f.getSeverity(),
//                        f.getFileName(),
//                        f.getLineNumber(),
//                        f.getMessage(),
//                        f.getSuggestion()
//                ))
//                .toList();
//    }
//
//    private ReportSummaryDto toSummary(CodeSubmission s) {
//        int totalFindings = (int) findingRepository.countBySubmissionId(s.getId());
//        int score = s.getMaintainabilityScore() != null ? s.getMaintainabilityScore() : 0;
//        return new ReportSummaryDto(
//                s.getId(),
//                s.getTitle(),
//                s.getStatus(),
//                s.getFiles().size(),
//                totalFindings,
//                score,
//                s.getCreatedAt()
//        );
//    }
//}
package com.jatin.codereview.service;

import com.jatin.codereview.dto.FindingDto;
import com.jatin.codereview.dto.ReportSummaryDto;
import com.jatin.codereview.entity.CodeSubmission;
import com.jatin.codereview.repository.CodeSubmissionRepository;
import com.jatin.codereview.repository.ReviewFindingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ReportService {

    private final CodeSubmissionRepository submissionRepository;
    private final ReviewFindingRepository findingRepository;

    public ReportService(CodeSubmissionRepository submissionRepository, ReviewFindingRepository findingRepository) {
        this.submissionRepository = submissionRepository;
        this.findingRepository = findingRepository;
    }

    public List<ReportSummaryDto> getUserReports(String email) {
        return submissionRepository.findByUserEmailOrderByCreatedAtDesc(email).stream()
                .map(this::toSummary)
                .toList();
    }

    public ReportSummaryDto getReportSummary(Long submissionId, String email) {
        CodeSubmission submission = submissionRepository.findByIdAndUserEmail(submissionId, email)
                .orElseThrow(() -> new IllegalArgumentException("Submission not found."));
        return toSummary(submission);
    }

    public List<FindingDto> getFindings(Long submissionId, String email) {
        CodeSubmission submission = submissionRepository.findByIdAndUserEmail(submissionId, email)
                .orElseThrow(() -> new IllegalArgumentException("Submission not found."));
        return findingRepository.findBySubmissionId(submission.getId()).stream()
                .map(f -> new FindingDto(
                        f.getId(),
                        f.getSourceTool(),
                        f.getCategory(),
                        f.getSeverity(),
                        f.getFileName(),
                        f.getLineNumber(),
                        f.getMessage(),
                        f.getSuggestion()
                ))
                .toList();
    }

    private ReportSummaryDto toSummary(CodeSubmission s) {
        int totalFindings = (int) findingRepository.countBySubmissionId(s.getId());
        int score = s.getMaintainabilityScore() != null ? s.getMaintainabilityScore() : 0;
        return new ReportSummaryDto(
                s.getId(),
                s.getTitle(),
                s.getStatus(),
                s.getFiles().size(),
                totalFindings,
                score,
                s.getCreatedAt()
        );
    }
}