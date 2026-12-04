package com.careerpilot.security;

import com.careerpilot.persistence.SysUser;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class JwtServiceTest {

    private static final String SECRET = "careerpilot-jwt-test-secret-32-bytes";
    private static final Duration IDLE_TIMEOUT = Duration.ofHours(8);
    private final AtomicReference<Instant> now = new AtomicReference<>(Instant.parse("2026-12-04T00:00:00Z"));
    private final Clock clock = mock(Clock.class);
    private final JwtService sessions = new JwtService(SECRET, IDLE_TIMEOUT, clock);

    JwtServiceTest() {
        when(clock.instant()).thenAnswer(invocation -> now.get());
    }

    @Test
    void activityExtendsSessionAndEightIdleHoursEndIt() {
        String token = issue();
        String id = sessions.parse(token).getId();

        advanceHours(7);
        assertTrue(sessions.renewIfActive(id));
        advanceHours(7);
        assertTrue(sessions.renewIfActive(id));
        advanceHours(8);
        assertFalse(sessions.renewIfActive(id));
        assertFalse(sessions.renewIfActive(id));
    }

    @Test
    void logoutEndsOnlyTheCurrentSessionAndRestartRejectsOldTokens() {
        String token = issue();
        String secondToken = issue();
        String id = sessions.parse(token).getId();
        String secondId = sessions.parse(secondToken).getId();

        sessions.revoke(token);
        assertFalse(sessions.renewIfActive(id));
        assertTrue(sessions.renewIfActive(secondId));

        JwtService restarted = new JwtService(SECRET, IDLE_TIMEOUT, clock);
        assertFalse(restarted.renewIfActive(restarted.parse(secondToken).getId()));
    }

    private String issue() {
        SysUser user = new SysUser();
        user.id = 1L;
        user.role = "student";
        return sessions.issue(user);
    }

    private void advanceHours(long hours) {
        now.updateAndGet(time -> time.plus(Duration.ofHours(hours)));
    }
}
