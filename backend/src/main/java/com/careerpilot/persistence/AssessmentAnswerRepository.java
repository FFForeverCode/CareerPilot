package com.careerpilot.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AssessmentAnswerRepository extends JpaRepository<AssessmentAnswer, Long> {
    void deleteByResultId(Long resultId);
}
