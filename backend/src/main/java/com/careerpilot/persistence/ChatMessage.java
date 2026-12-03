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
@Table(name = "chat_message")
public class ChatMessage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(name = "session_id", nullable = false)
    public Long sessionId;

    @Column(nullable = false)
    public String sender;

    @Column(nullable = false)
    public String content;

    @Column(name = "mock_flag", nullable = false)
    public Integer mockFlag = 0;

    @Column(name = "created_at", nullable = false)
    public String createdAt;

    @PrePersist
    void creating() {
        if (createdAt == null) {
            createdAt = Times.now();
        }
    }
}
