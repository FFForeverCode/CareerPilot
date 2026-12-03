package com.careerpilot.service;

import com.careerpilot.common.ApiException;
import com.careerpilot.common.Times;
import com.careerpilot.domain.Rules;
import com.careerpilot.persistence.StudentProfile;
import com.careerpilot.persistence.StudentProfileRepository;
import com.careerpilot.persistence.SysUser;
import com.careerpilot.persistence.SysUserRepository;
import com.careerpilot.security.JwtService;
import com.careerpilot.web.Payloads.LoginRequest;
import com.careerpilot.web.Payloads.RegisterRequest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class AuthService {

    private final SysUserRepository users;
    private final StudentProfileRepository profiles;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuditService auditService;

    public AuthService(SysUserRepository users, StudentProfileRepository profiles, PasswordEncoder passwordEncoder,
                       JwtService jwtService, AuditService auditService) {
        this.users = users;
        this.profiles = profiles;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.auditService = auditService;
    }

    @Transactional
    public Map<String, Object> register(RegisterRequest request) {
        String studentNo = request.studentNo() == null ? "" : request.studentNo().trim();
        String studentNoError = Rules.studentNoError(studentNo);
        if (studentNoError != null) {
            throw new ApiException(studentNoError);
        }
        if (users.findByStudentNo(studentNo).isPresent()) {
            throw new ApiException("该学号已存在，请直接登录或换一个学号。");
        }
        String passwordError = Rules.passwordError(request.password());
        if (passwordError != null) {
            throw new ApiException(passwordError);
        }
        SysUser user = new SysUser();
        user.studentNo = studentNo;
        user.passwordHash = passwordEncoder.encode(request.password());
        user.role = "student";
        user.realName = Rules.placeholderName(studentNo);
        user.status = 1;
        user.failCount = 0;
        users.save(user);

        StudentProfile profile = new StudentProfile();
        profile.userId = user.id;
        profile.rankBand = "未填";
        profile.completeFlag = 0;
        profiles.save(profile);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", user.id);
        return data;
    }

    @Transactional(noRollbackFor = ApiException.class)
    public Map<String, Object> login(LoginRequest request) {
        String studentNo = request.studentNo() == null ? "" : request.studentNo().trim();
        String studentNoError = Rules.studentNoError(studentNo);
        if (studentNoError != null) {
            throw new ApiException(studentNoError);
        }
        if (request.password() == null || request.password().isBlank()) {
            throw new ApiException("请输入密码。");
        }
        SysUser user = users.findByStudentNo(studentNo)
                .orElseThrow(() -> new ApiException("学号或密码不正确。"));
        if (user.status != null && user.status == 0) {
            throw new ApiException("该账号已停用，请联系管理员。");
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime locked = Times.parse(user.lockedUntil);
        if (locked != null && locked.isAfter(now)) {
            long minutes = Math.max(1, Duration.between(now, locked).toMinutes()
                    + (Duration.between(now, locked).getSeconds() % 60 == 0 ? 0 : 1));
            throw new ApiException("连续登录失败次数过多，账号已锁定，请 " + minutes + " 分钟后再试。");
        }
        if (locked != null) {
            user.failCount = 0;
            user.lockedUntil = null;
        }
        if (!passwordEncoder.matches(request.password(), user.passwordHash)) {
            int fails = (user.failCount == null ? 0 : user.failCount) + 1;
            user.failCount = fails;
            if (fails >= 5) {
                user.lockedUntil = now.plusMinutes(15).format(Times.FMT);
                users.save(user);
                throw new ApiException("连续 5 次登录失败，账号已锁定 15 分钟。");
            }
            users.save(user);
            throw new ApiException("学号或密码不正确，还可以尝试 " + (5 - fails) + " 次。");
        }
        user.failCount = 0;
        user.lockedUntil = null;
        users.save(user);
        auditService.write(user.id, "登录", "sys_user", String.valueOf(user.id));

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("token", jwtService.issue(user));
        data.put("user", userView(user));
        return data;
    }

    public Map<String, Object> me(SysUser user) {
        return userView(user);
    }

    public static Map<String, Object> userView(SysUser user) {
        Map<String, Object> view = new LinkedHashMap<>();
        view.put("id", user.id);
        view.put("studentNo", user.studentNo);
        view.put("realName", user.realName);
        view.put("role", user.role);
        view.put("status", user.status);
        return view;
    }
}
