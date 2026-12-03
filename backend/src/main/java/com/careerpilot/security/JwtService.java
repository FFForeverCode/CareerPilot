package com.careerpilot.security;

import com.careerpilot.persistence.SysUser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class JwtService {

    private final SecretKey key;
    private final long expireHours;
    private final Map<String, Long> revokedUntil = new ConcurrentHashMap<>();

    public JwtService(@Value("${careerpilot.jwt.secret}") String secret,
                      @Value("${careerpilot.jwt.expire-hours}") long expireHours) {
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.expireHours = expireHours;
    }

    public String issue(SysUser user) {
        String jti = UUID.randomUUID().toString();
        Instant now = Instant.now();
        return Jwts.builder()
                .id(jti)
                .subject(String.valueOf(user.id))
                .claim("role", user.role)
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plus(expireHours, ChronoUnit.HOURS)))
                .signWith(key)
                .compact();
    }

    public Claims parse(String token) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }

    public void revoke(String token) {
        Claims claims = parse(token);
        if (claims.getId() != null && claims.getExpiration() != null) {
            revokedUntil.put(claims.getId(), claims.getExpiration().getTime());
        }
    }

    public boolean isRevoked(String jti) {
        if (jti == null) {
            return false;
        }
        Long until = revokedUntil.get(jti);
        if (until == null) {
            return false;
        }
        if (until < System.currentTimeMillis()) {
            revokedUntil.remove(jti);
            return false;
        }
        return true;
    }
}
