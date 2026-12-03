package com.careerpilot.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CareerPlanRepository extends JpaRepository<CareerPlan, Long> {
    List<CareerPlan> findByUserIdOrderByIdDesc(Long userId);

    long countByUserId(Long userId);
}
