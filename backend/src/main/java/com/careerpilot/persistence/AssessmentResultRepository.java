package com.careerpilot.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface AssessmentResultRepository extends JpaRepository<AssessmentResult, Long> {
    List<AssessmentResult> findByUserIdOrderByCreatedAtAscIdAsc(Long userId);

    Optional<AssessmentResult> findFirstByUserIdOrderByCreatedAtDescIdDesc(Long userId);

    @Query("select count(distinct r.userId) from AssessmentResult r")
    long countDistinctUsers();
}
