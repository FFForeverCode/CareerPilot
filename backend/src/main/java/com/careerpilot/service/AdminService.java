package com.careerpilot.service;

import com.careerpilot.common.ApiException;
import com.careerpilot.persistence.CareerPlanRepository;
import com.careerpilot.persistence.OperationLog;
import com.careerpilot.persistence.OperationLogRepository;
import com.careerpilot.persistence.StudentProfileRepository;
import com.careerpilot.persistence.AssessmentResultRepository;
import com.careerpilot.persistence.SysConfig;
import com.careerpilot.persistence.SysConfigRepository;
import com.careerpilot.persistence.SysUser;
import com.careerpilot.persistence.SysUserRepository;
import com.careerpilot.web.Payloads.ConfigUpdate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class AdminService {

    private static final String PASSWORD_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";

    private final SysUserRepository users;
    private final SysConfigRepository configs;
    private final StudentProfileRepository profiles;
    private final AssessmentResultRepository results;
    private final CareerPlanRepository plans;
    private final OperationLogRepository logs;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;
    private final SecureRandom random = new SecureRandom();

    public AdminService(SysUserRepository users, SysConfigRepository configs, StudentProfileRepository profiles,
                        AssessmentResultRepository results, CareerPlanRepository plans, OperationLogRepository logs,
                        PasswordEncoder passwordEncoder, AuditService auditService) {
        this.users = users;
        this.configs = configs;
        this.profiles = profiles;
        this.results = results;
        this.plans = plans;
        this.logs = logs;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
    }

    @Transactional
    public Map<String, Object> resetPassword(Long adminId, Long userId) {
        SysUser user = users.findById(userId).orElseThrow(() -> new ApiException("用户不存在。"));
        if ("admin".equals(user.role) && user.id.equals(adminId)) {
            throw new ApiException("不能在这里重置自己的管理员密码。");
        }
        String password = randomPassword();
        user.passwordHash = passwordEncoder.encode(password);
        user.failCount = 0;
        user.lockedUntil = null;
        user.status = user.status == null ? 1 : user.status;
        users.save(user);
        auditService.write(adminId, "重置密码", "sys_user", String.valueOf(user.id));
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("userId", user.id);
        data.put("studentNo", user.studentNo);
        data.put("newPassword", password);
        return data;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> config() {
        return configView(loadConfig());
    }

    @Transactional
    public Map<String, Object> updateConfig(Long adminId, ConfigUpdate request) {
        SysConfig config = loadConfig();
        if (request.timeoutSeconds() == null || request.timeoutSeconds() < 5 || request.timeoutSeconds() > 60) {
            throw new ApiException("超时只能设置 5～60 秒。");
        }
        if (request.apiUrl() == null || request.apiUrl().isBlank() || request.modelName() == null || request.modelName().isBlank()) {
            throw new ApiException("请填写接口地址和模型名。");
        }
        if (request.disclaimer() == null || request.disclaimer().isBlank()) {
            throw new ApiException("请填写免责声明。");
        }
        config.apiUrl = request.apiUrl().trim();
        config.modelName = request.modelName().trim();
        config.timeoutSeconds = request.timeoutSeconds();
        config.assistantOn = Boolean.TRUE.equals(request.assistantOn()) ? 1 : 0;
        config.mockOn = Boolean.TRUE.equals(request.mockOn()) ? 1 : 0;
        config.disclaimer = request.disclaimer().trim();
        configs.save(config);
        auditService.write(adminId, "改参数", "sys_config", "1");
        return configView(config);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> stats() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("studentCount", users.countByRole("student"));
        data.put("studentCountNote", "含停用");
        data.put("profileCompleteCount", profiles.countByCompleteFlag(1));
        data.put("assessedCount", results.countDistinctUsers());
        data.put("planCount", plans.count());
        return data;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> logs(Long userId, String action) {
        return logs.search(userId, action).stream().limit(200).map(this::logView).toList();
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> students(String keyword) {
        return users.searchStudents(keyword == null ? "" : keyword.trim()).stream().map(user -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("id", user.id);
            row.put("studentNo", user.studentNo);
            row.put("realName", user.realName);
            row.put("status", user.status);
            row.put("planCount", plans.countByUserId(user.id));
            profiles.findByUserId(user.id).ifPresent(profile -> {
                row.put("grade", profile.grade);
                row.put("major", profile.major);
                row.put("preference", profile.preference);
                row.put("completeFlag", profile.completeFlag);
            });
            return row;
        }).toList();
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> studentOptions() {
        return users.searchStudents("").stream().map(user -> Map.<String, Object>of(
                "id", user.id, "name", user.realName, "studentNo", user.studentNo)).toList();
    }

    private SysConfig loadConfig() {
        return configs.findById(1L).orElseThrow(() -> new ApiException("系统参数不存在。"));
    }

    private Map<String, Object> configView(SysConfig config) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("apiUrl", config.apiUrl);
        data.put("modelName", config.modelName);
        data.put("timeoutSeconds", config.timeoutSeconds);
        data.put("assistantOn", config.assistantOn != null && config.assistantOn == 1);
        data.put("mockOn", config.mockOn != null && config.mockOn == 1);
        data.put("disclaimer", config.disclaimer);
        return data;
    }

    private Map<String, Object> logView(OperationLog row) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", row.id);
        data.put("userId", row.userId);
        if (row.userId != null) {
            users.findById(row.userId).ifPresent(user -> {
                data.put("studentNo", user.studentNo);
                data.put("realName", user.realName);
            });
        }
        data.put("action", row.action);
        data.put("targetType", row.targetType);
        data.put("targetId", row.targetId);
        data.put("clientIp", row.clientIp);
        data.put("createdAt", row.createdAt);
        return data;
    }

    private String randomPassword() {
        StringBuilder builder = new StringBuilder();
        builder.append('A');
        builder.append('7');
        for (int i = 0; i < 8; i++) {
            builder.append(PASSWORD_CHARS.charAt(random.nextInt(PASSWORD_CHARS.length())));
        }
        return builder.toString();
    }
}
