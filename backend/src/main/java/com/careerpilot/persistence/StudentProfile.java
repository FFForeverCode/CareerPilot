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
@Table(name = "student_profile")
public class StudentProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(name = "user_id", nullable = false, unique = true)
    public Long userId;

    public String grade;
    public String major;

    @Column(name = "rank_band", nullable = false)
    public String rankBand = "未填";

    public String preference;
    public String gender;

    @Column(name = "class_name")
    public String className;

    public String phone;
    public String email;
    public String city;
    public String intro;

    @Column(name = "complete_flag", nullable = false)
    public Integer completeFlag = 0;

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
