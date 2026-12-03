package com.careerpilot.web;

import com.careerpilot.common.ApiResponse;
import com.careerpilot.persistence.SysUser;
import com.careerpilot.persistence.SysUserRepository;
import com.careerpilot.security.CurrentUser;
import com.careerpilot.security.JwtService;
import com.careerpilot.security.UserPrincipal;
import com.careerpilot.service.AuthService;
import com.careerpilot.web.Payloads.LoginRequest;
import com.careerpilot.web.Payloads.RegisterRequest;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController {

    private final AuthService authService;
    private final JwtService jwtService;
    private final SysUserRepository users;

    public AuthController(AuthService authService, JwtService jwtService, SysUserRepository users) {
        this.authService = authService;
        this.jwtService = jwtService;
        this.users = users;
    }

    @PostMapping("/api/auth/register")
    public ApiResponse<?> register(@RequestBody RegisterRequest request) {
        return ApiResponse.ok("注册成功，请用新账号登录。", authService.register(request));
    }

    @PostMapping("/api/auth/login")
    public ApiResponse<?> login(@RequestBody LoginRequest request) {
        return ApiResponse.ok("登录成功。", authService.login(request));
    }

    @PostMapping("/api/auth/logout")
    public ApiResponse<Void> logout(HttpServletRequest request) {
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header != null && header.startsWith("Bearer ")) {
            jwtService.revoke(header.substring(7).trim());
        }
        return ApiResponse.ok("已退出登录。", null);
    }

    @GetMapping("/api/auth/me")
    public ApiResponse<?> me() {
        UserPrincipal principal = CurrentUser.require();
        SysUser user = users.findById(principal.id()).orElseThrow();
        return ApiResponse.ok("已获取当前用户。", authService.me(user));
    }
}
