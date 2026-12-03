package com.careerpilot.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AssessmentAnswerRepository extends JpaRepository<AssessmentAnswer, Long> {
    boolean existsByQuestionId(Long questionId);

    void deleteByResultId(Long resultId);
}
