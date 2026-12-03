package com.careerpilot.service;

import com.careerpilot.persistence.OperationLog;
import com.careerpilot.persistence.OperationLogRepository;
import com.careerpilot.security.ClientIp;
import com.careerpilot.security.UserPrincipal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditService {

    private static final Logger log = LoggerFactory.getLogger(AuditService.class);

    private final OperationLogRepository logs;

    public AuditService(OperationLogRepository logs) {
        this.logs = logs;
    }

    @Transactional
    public void write(Long userId, String action, String targetType, String targetId) {
        OperationLog row = new OperationLog();
        row.userId = userId;
        row.action = action;
        row.targetType = targetType;
        row.targetId = targetId;
        row.clientIp = ClientIp.current();
        logs.save(row);
    }

    @Transactional
    public void deny(String path) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !(authentication.getPrincipal() instanceof UserPrincipal principal)) {
                return;
            }
            write(principal.id(), "拒绝", "api", path);
        } catch (RuntimeException ex) {
            log.warn("写入拒绝日志失败：{}", ex.toString());
        }
    }
}
