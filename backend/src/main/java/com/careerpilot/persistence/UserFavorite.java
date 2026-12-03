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
@Table(name = "user_favorite")
public class UserFavorite {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(name = "user_id", nullable = false)
    public Long userId;

    @Column(name = "direction_id", nullable = false)
    public Long directionId;

    @Column(name = "created_at", nullable = false)
    public String createdAt;

    @PrePersist
    void creating() {
        if (createdAt == null) {
            createdAt = Times.now();
        }
    }
}
