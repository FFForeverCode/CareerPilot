package com.careerpilot.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssessmentQuestionRepository extends JpaRepository<AssessmentQuestion, Long> {
    List<AssessmentQuestion> findByEnabledOrderBySortNoAscIdAsc(Integer enabled);

    long countByEnabled(Integer enabled);

    List<AssessmentQuestion> findAllByOrderBySortNoAscIdAsc();
}
