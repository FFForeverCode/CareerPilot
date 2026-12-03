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
@Table(name = "assessment_result")
public class AssessmentResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(name = "user_id", nullable = false)
    public Long userId;

    @Column(name = "score_r", nullable = false)
    public Integer scoreR = 0;

    @Column(name = "score_i", nullable = false)
    public Integer scoreI = 0;

    @Column(name = "score_a", nullable = false)
    public Integer scoreA = 0;

    @Column(name = "score_s", nullable = false)
    public Integer scoreS = 0;

    @Column(name = "score_e", nullable = false)
    public Integer scoreE = 0;

    @Column(name = "score_c", nullable = false)
    public Integer scoreC = 0;

    @Column(nullable = false)
    public String top1;

    @Column(nullable = false)
    public String top2;

    @Column(name = "tie_flag", nullable = false)
    public Integer tieFlag = 0;

    @Column(name = "created_at", nullable = false)
    public String createdAt;

    @PrePersist
    void creating() {
        if (createdAt == null) {
            createdAt = Times.now();
        }
    }
}
