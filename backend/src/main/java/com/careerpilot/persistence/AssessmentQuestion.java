package com.careerpilot.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import com.careerpilot.common.Times;

@Entity
@Table(name = "assessment_question")
public class AssessmentQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false)
    public String stem;

    @Column(name = "option_a", nullable = false)
    public String optionA;

    @Column(name = "option_b", nullable = false)
    public String optionB;

    @Column(name = "type_a", nullable = false)
    public String typeA;

    @Column(name = "type_b", nullable = false)
    public String typeB;

    @Column(name = "sort_no", nullable = false)
    public Integer sortNo = 0;

    @Column(nullable = false)
    public Integer enabled = 1;

    @Column(name = "ever_answered", nullable = false)
    public int everAnswered;

    @Column(name = "created_at", nullable = false)
    public String createdAt;

    @Column(name = "updated_at", nullable = false)
    public String updatedAt;

    @PrePersist
    void creating() {
        String now = Times.now();
        if (createdAt == null) {
            createdAt = now;
        }
        updatedAt = now;
    }

    @PreUpdate
    void updating() {
        updatedAt = Times.now();
    }
}
