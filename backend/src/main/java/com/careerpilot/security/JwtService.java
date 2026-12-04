package com.careerpilot.security;

import com.careerpilot.persistence.SysUser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtParser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class JwtService {

    private final SecretKey key;
    private final JwtParser parser;
    private final Duration idleTimeout;
    private final Clock clock;
    private final ConcurrentHashMap<String, Instant> activeSessions = new ConcurrentHashMap<>();

    @Autowired
    public JwtService(@Value("${careerpilot.jwt.secret}") String secret,
                      @Value("${careerpilot.jwt.idle-timeout}") Duration idleTimeout) {
        this(secret, idleTimeout, Clock.systemUTC());
    }

    JwtService(String secret, Duration idleTimeout, Clock clock) {
        if (idleTimeout.isZero() || idleTimeout.isNegative()) {
            throw new IllegalArgumentException("JWT 空闲超时必须大于零。");
        }
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.parser = Jwts.parser().verifyWith(key).build();
        this.idleTimeout = idleTimeout;
        this.clock = clock;
    }

    public String issue(SysUser user) {
        String jti = UUID.randomUUID().toString();
        Instant now = clock.instant();
        String token = Jwts.builder()
                .id(jti)
                .subject(String.valueOf(user.id))
                .claim("role", user.role)
                .issuedAt(Date.from(now))
                .signWith(key)
                .compact();
        activeSessions.entrySet().removeIf(entry -> !now.isBefore(entry.getValue()));
        activeSessions.put(jti, now.plus(idleTimeout));
        return token;
    }

    Claims parse(String token) {
        return parser.parseSignedClaims(token).getPayload();
    }

    boolean renewIfActive(String jti) {
        if (jti == null) {
            return false;
        }
        return activeSessions.computeIfPresent(jti, (id, deadline) -> {
            Instant now = clock.instant();
            return now.isBefore(deadline) ? now.plus(idleTimeout) : null;
        }) != null;
    }

    public void revoke(String token) {
        Claims claims = parse(token);
        if (claims.getId() != null) {
            activeSessions.remove(claims.getId());
        }
    }
}
