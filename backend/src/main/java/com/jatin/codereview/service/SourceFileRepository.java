package com.jatin.codereview.repository;

import com.jatin.codereview.entity.SourceFile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SourceFileRepository extends JpaRepository<SourceFile, Long> {
    List<SourceFile> findBySubmissionId(Long submissionId);
}