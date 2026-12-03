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
@Table(name = "career_plan")
public class CareerPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(name = "user_id", nullable = false)
    public Long userId;

    @Column(name = "session_id")
    public Long sessionId;

    @Column(nullable = false)
    public String content;

    @Column(nullable = false)
    public String source;

    @Column(name = "created_at", nullable = false)
    public String createdAt;

    @PrePersist
    void creating() {
        if (createdAt == null) {
            createdAt = Times.now();
        }
    }
}
