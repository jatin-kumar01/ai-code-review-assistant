//package com.jatin.codereview.repository;
//
//import com.jatin.codereview.entity.CodeSubmission;
//import org.springframework.data.jpa.repository.JpaRepository;
//
//import java.util.List;
//import java.util.Optional;
//
//public interface CodeSubmissionRepository extends JpaRepository<CodeSubmission, Long> {
//    @EntityGraph(attributePaths = "files")
//    List<CodeSubmission> findByUserEmailOrderByCreatedAtDesc(String email);
//    @EntityGraph(attributePaths = "files")
////    Optional<CodeSubmission> findByIdAndUserEmail(Long id, String email);
//}
package com.jatin.codereview.repository;

import com.jatin.codereview.entity.CodeSubmission;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CodeSubmissionRepository extends JpaRepository<CodeSubmission, Long> {

    @EntityGraph(attributePaths = "files")
    List<CodeSubmission> findByUserEmailOrderByCreatedAtDesc(String email);

    @EntityGraph(attributePaths = "files")
    Optional<CodeSubmission> findByIdAndUserEmail(Long id, String email);
}