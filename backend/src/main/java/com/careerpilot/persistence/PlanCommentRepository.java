package com.careerpilot.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PlanCommentRepository extends JpaRepository<PlanComment, Long> {
    Optional<PlanComment> findByPlanId(Long planId);
}
