package com.careerpilot.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import com.careerpilot.common.Times;

@Entity
@Table(name = "plan_comment")
public class PlanComment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(name = "plan_id", nullable = false, unique = true)
    public Long planId;

    @Column(name = "teacher_id", nullable = false)
    public Long teacherId;

    @Column(nullable = false)
    public String content;

    @Column(name = "created_at", nullable = false)
    public String createdAt;

    @PrePersist
    void creating() {
        if (createdAt == null) {
            createdAt = Times.now();
        }
    }
}
