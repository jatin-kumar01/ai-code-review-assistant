package com.jatin.codereview.repository;

import com.jatin.codereview.entity.ReviewFinding;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewFindingRepository extends JpaRepository<ReviewFinding, Long> {
    List<ReviewFinding> findBySubmissionId(Long submissionId);
    long countBySubmissionId(Long submissionId);
}
