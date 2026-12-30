package br.com.tmvinicius.home.hub.infrastructure.security.ratelimit;

import br.com.tmvinicius.home.hub.domain.model.user.Email;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryLoginAttemptLimiterTest {

    private static final int MAX_ATTEMPTS = 5;
    private static final Duration WINDOW = Duration.ofMinutes(15);

    private MutableClock clock;
    private InMemoryLoginAttemptLimiter limiter;
    private Email email;

    @BeforeEach
    void setUp() {
        clock = new MutableClock(Instant.parse("2026-01-01T00:00:00Z"));
        limiter = new InMemoryLoginAttemptLimiter(MAX_ATTEMPTS, WINDOW, clock);
        email = new Email("user@homehub.dev");
    }

    @Test
    void shouldNotBlockWhenFailuresAreBelowLimit() {
        registerFailures(email, MAX_ATTEMPTS - 1);

        assertFalse(limiter.isBlocked(email));
    }

    @Test
    void shouldBlockWhenFailuresReachLimit() {
        registerFailures(email, MAX_ATTEMPTS);

        assertTrue(limiter.isBlocked(email));
    }

    @Test
    void shouldUnblockWhenResetIsCalled() {
        registerFailures(email, MAX_ATTEMPTS);

        limiter.reset(email);

        assertFalse(limiter.isBlocked(email));
    }

    @Test
    void shouldNotBlockWhenWindowHasPassed() {
        registerFailures(email, MAX_ATTEMPTS);
        assertTrue(limiter.isBlocked(email));

        clock.advance(WINDOW.plusSeconds(1));

        assertFalse(limiter.isBlocked(email));
    }

    @Test
    void shouldShareCounterWhenEmailsDifferOnlyByCase() {
        Email upperCase = new Email("USER@homehub.dev");

        registerFailures(email, MAX_ATTEMPTS - 1);
        limiter.registerFailure(upperCase);

        assertAll(
                () -> assertTrue(limiter.isBlocked(email)),
                () -> assertTrue(limiter.isBlocked(upperCase))
        );
    }

    @Test
    void shouldNotBlockOtherEmailWhenOneEmailIsBlocked() {
        registerFailures(email, MAX_ATTEMPTS);

        assertFalse(limiter.isBlocked(new Email("other@homehub.dev")));
    }

    private void registerFailures(Email target, int times) {
        for (int i = 0; i < times; i++) {
            limiter.registerFailure(target);
        }
    }

    private static final class MutableClock extends Clock {

        private Instant now;

        MutableClock(Instant start) {
            this.now = start;
        }

        void advance(Duration duration) {
            now = now.plus(duration);
        }

        @Override
        public java.time.ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(java.time.ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return now;
        }
    }
}
