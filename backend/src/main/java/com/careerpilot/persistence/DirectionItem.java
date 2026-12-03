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
@Table(name = "direction_item")
public class DirectionItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, unique = true)
    public String name;

    @Column(nullable = false)
    public String category;

    @Column(name = "holland_tags", nullable = false)
    public String hollandTags;

    @Column(nullable = false)
    public String summary;

    @Column(name = "action_text", nullable = false)
    public String actionText;

    @Column(nullable = false)
    public Integer status = 1;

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
