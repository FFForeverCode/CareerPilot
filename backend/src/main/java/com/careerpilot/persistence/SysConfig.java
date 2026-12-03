package com.careerpilot.persistence;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import com.careerpilot.common.Times;

@Entity
@Table(name = "sys_config")
public class SysConfig {

    @Id
    public Long id;

    @Column(name = "api_url", nullable = false)
    public String apiUrl;

    @Column(name = "model_name", nullable = false)
    public String modelName;

    @Column(name = "timeout_seconds", nullable = false)
    public Integer timeoutSeconds;

    @Column(name = "assistant_on", nullable = false)
    public Integer assistantOn;

    @Column(name = "mock_on", nullable = false)
    public Integer mockOn;

    @Column(nullable = false)
    public String disclaimer;

    @Column(name = "updated_at", nullable = false)
    public String updatedAt;

    @PreUpdate
    void updating() {
        updatedAt = Times.now();
    }
}
