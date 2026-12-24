//package com.jatin.codereview.service;
//
//import com.jatin.codereview.dto.SubmissionRequest;
//import com.jatin.codereview.dto.SubmissionResponse;
//import com.jatin.codereview.entity.CodeSubmission;
//import com.jatin.codereview.entity.ReviewFinding;
//import com.jatin.codereview.entity.SourceFile;
//import com.jatin.codereview.entity.User;
//import com.jatin.codereview.repository.CodeSubmissionRepository;
//import com.jatin.codereview.repository.ReviewFindingRepository;
//import com.jatin.codereview.repository.UserRepository;
//import org.springframework.scheduling.annotation.Async;
//import org.springframework.stereotype.Service;
//import org.springframework.web.multipart.MultipartFile;
//
//import java.util.List;
//import java.util.Map;
//
//@Service
//public class ReviewPipelineService {
//
//    private final UserRepository userRepository;
//    private final CodeSubmissionRepository submissionRepository;
//    private final ReviewFindingRepository findingRepository;
//    private final FileExtractionService fileExtractionService;
//    private final StaticAnalysisService staticAnalysisService;
//    private final AiReviewService aiReviewService;
//
//    public ReviewPipelineService(
//            UserRepository userRepository,
//            CodeSubmissionRepository submissionRepository,
//            ReviewFindingRepository findingRepository,
//            FileExtractionService fileExtractionService,
//            StaticAnalysisService staticAnalysisService,
//            AiReviewService aiReviewService) {
//        this.userRepository = userRepository;
//        this.submissionRepository = submissionRepository;
//        this.findingRepository = findingRepository;
//        this.fileExtractionService = fileExtractionService;
//        this.staticAnalysisService = staticAnalysisService;
//        this.aiReviewService = aiReviewService;
//    }
//
//    public SubmissionResponse submitSnippet(String userEmail, SubmissionRequest request) {
//        User user = getUser(userEmail);
//        CodeSubmission submission = new CodeSubmission();
//        submission.setUser(user);
//        submission.setTitle(request.title());
//        submission.setSubmissionType("SNIPPET");
//
//        SourceFile sourceFile = new SourceFile();
//        sourceFile.setSubmission(submission);
//        sourceFile.setFileName(request.fileName());
//        sourceFile.setContent(request.code());
//        submission.getFiles().add(sourceFile);
//
//        CodeSubmission saved = submissionRepository.save(submission);
//        runPipelineAsync(saved.getId());
//        return new SubmissionResponse(saved.getId(), saved.getTitle(), saved.getStatus(), saved.getCreatedAt());
//    }
//
//    public SubmissionResponse submitFile(String userEmail, String title, MultipartFile file) {
//        User user = getUser(userEmail);
//        Map<String, String> extracted = fileExtractionService.extractSupportedFiles(file);
//
//        CodeSubmission submission = new CodeSubmission();
//        submission.setUser(user);
//        submission.setTitle(title);
//        submission.setSubmissionType("UPLOAD");
//
//        for (Map.Entry<String, String> entry : extracted.entrySet()) {
//            SourceFile sf = new SourceFile();
//            sf.setSubmission(submission);
//            sf.setFileName(entry.getKey());
//            sf.setContent(entry.getValue());
//            submission.getFiles().add(sf);
//        }
//
//        CodeSubmission saved = submissionRepository.save(submission);
//        runPipelineAsync(saved.getId());
//        return new SubmissionResponse(saved.getId(), saved.getTitle(), saved.getStatus(), saved.getCreatedAt());
//    }
//
//    @Async("reviewTaskExecutor")
//    public void runPipelineAsync(Long submissionId) {
//        CodeSubmission submission = submissionRepository.findById(submissionId).orElseThrow();
//        try {
//            submission.setStatus("PROCESSING");
//            submissionRepository.save(submission);
//
//            List<SourceFile> files = submission.getFiles();
//            List<ReviewFinding> staticFindings = staticAnalysisService.analyze(submission, files);
//            List<ReviewFinding> aiFindings = aiReviewService.review(submission, files);
//
//            findingRepository.saveAll(staticFindings);
//            findingRepository.saveAll(aiFindings);
//
//            int total = staticFindings.size() + aiFindings.size();
//            int score = Math.max(0, 100 - (total * 5));
//            submission.setMaintainabilityScore(score);
//            submission.setStatus("COMPLETED");
//            submissionRepository.save(submission);
//        } catch (Exception e) {
//            submission.setStatus("FAILED");
//            submissionRepository.save(submission);
//        }
//    }
//
//    private User getUser(String email) {
//        return userRepository.findByEmail(email)
//                .orElseThrow(() -> new IllegalArgumentException("User not found: " + email));
//    }
//}
package com.jatin.codereview.service;

import com.jatin.codereview.dto.SubmissionRequest;
import com.jatin.codereview.dto.SubmissionResponse;
import com.jatin.codereview.entity.CodeSubmission;
import com.jatin.codereview.entity.ReviewFinding;
import com.jatin.codereview.entity.SourceFile;
import com.jatin.codereview.entity.User;
import com.jatin.codereview.repository.CodeSubmissionRepository;
import com.jatin.codereview.repository.ReviewFindingRepository;
import com.jatin.codereview.repository.SourceFileRepository;
import com.jatin.codereview.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@Service
public class ReviewPipelineService {

    private static final Logger log = LoggerFactory.getLogger(ReviewPipelineService.class);

    private final UserRepository userRepository;
    private final CodeSubmissionRepository submissionRepository;
    private final SourceFileRepository sourceFileRepository;
    private final ReviewFindingRepository findingRepository;
    private final FileExtractionService fileExtractionService;
    private final StaticAnalysisService staticAnalysisService;
    private final AiReviewService aiReviewService;

    public ReviewPipelineService(
            UserRepository userRepository,
            CodeSubmissionRepository submissionRepository,
            SourceFileRepository sourceFileRepository,
            ReviewFindingRepository findingRepository,
            FileExtractionService fileExtractionService,
            StaticAnalysisService staticAnalysisService,
            AiReviewService aiReviewService) {
        this.userRepository = userRepository;
        this.submissionRepository = submissionRepository;
        this.sourceFileRepository = sourceFileRepository;
        this.findingRepository = findingRepository;
        this.fileExtractionService = fileExtractionService;
        this.staticAnalysisService = staticAnalysisService;
        this.aiReviewService = aiReviewService;
    }

    public SubmissionResponse submitSnippet(String userEmail, SubmissionRequest request) {
        User user = getUser(userEmail);
        CodeSubmission submission = new CodeSubmission();
        submission.setUser(user);
        submission.setTitle(request.title());
        submission.setSubmissionType("SNIPPET");

        SourceFile sourceFile = new SourceFile();
        sourceFile.setSubmission(submission);
        sourceFile.setFileName(request.fileName());
        sourceFile.setContent(request.code());
        submission.getFiles().add(sourceFile);

        CodeSubmission saved = submissionRepository.save(submission);
        runPipelineAsync(saved.getId());
        return new SubmissionResponse(saved.getId(), saved.getTitle(), saved.getStatus(), saved.getCreatedAt());
    }

    public SubmissionResponse submitFile(String userEmail, String title, MultipartFile file) {
        User user = getUser(userEmail);
        Map<String, String> extracted = fileExtractionService.extractSupportedFiles(file);

        CodeSubmission submission = new CodeSubmission();
        submission.setUser(user);
        submission.setTitle(title);
        submission.setSubmissionType("UPLOAD");

        for (Map.Entry<String, String> entry : extracted.entrySet()) {
            SourceFile sf = new SourceFile();
            sf.setSubmission(submission);
            sf.setFileName(entry.getKey());
            sf.setContent(entry.getValue());
            submission.getFiles().add(sf);
        }

        CodeSubmission saved = submissionRepository.save(submission);
        runPipelineAsync(saved.getId());
        return new SubmissionResponse(saved.getId(), saved.getTitle(), saved.getStatus(), saved.getCreatedAt());
    }

    @Async("reviewTaskExecutor")
    public void runPipelineAsync(Long submissionId) {
        CodeSubmission submission = submissionRepository.findById(submissionId).orElseThrow();
        try {
            submission.setStatus("PROCESSING");
            submissionRepository.save(submission);

            List<SourceFile> files = sourceFileRepository.findBySubmissionId(submissionId);
            List<ReviewFinding> staticFindings = staticAnalysisService.analyze(submission, files);
            List<ReviewFinding> aiFindings = aiReviewService.review(submission, files);

            findingRepository.saveAll(staticFindings);
            findingRepository.saveAll(aiFindings);

            int total = staticFindings.size() + aiFindings.size();
            int score = Math.max(0, 100 - (total * 5));
            submission.setMaintainabilityScore(score);
            submission.setStatus("COMPLETED");
            submissionRepository.save(submission);
        } catch (Exception e) {
            log.error("Pipeline failed for submission {}", submissionId, e);
            submission.setStatus("FAILED");
            submissionRepository.save(submission);
        }
    }

    private User getUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + email));
    }
}