package br.com.tmvinicius.home.hub.infrastructure.security.ratelimit;

import br.com.tmvinicius.home.hub.domain.model.user.Email;
import br.com.tmvinicius.home.hub.domain.port.out.auth.LoginAttemptLimiter;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryLoginAttemptLimiter implements LoginAttemptLimiter {


    private final Map<String, Deque<Instant>> failures = new ConcurrentHashMap<>();
    private final int maxAttempts;
    private final Duration window;
    private final Clock clock;

    public InMemoryLoginAttemptLimiter(int maxAttempts, Duration window, Clock clock) {
        this.maxAttempts = maxAttempts;
        this.window = window;
        this.clock = clock;
    }


    @Override
    public boolean isBlocked(Email email) {
        Deque<Instant> attempts = failures.get(key(email));
        if (attempts == null) {
            return false;
        }
        synchronized (attempts) {
            removeExpired(attempts);
            return attempts.size() >= maxAttempts;
        }
    }

    @Override
    public void registerFailure(Email email) {
        Deque<Instant> attempts = failures.computeIfAbsent(key(email), k -> new ArrayDeque<>());
        synchronized (attempts) {
            removeExpired(attempts);
            attempts.addLast(clock.instant());
        }
    }

    @Override
    public void reset(Email email) {
        failures.remove(key(email));
    }

    private void removeExpired(Deque<Instant> attempts) {
        Instant limit = clock.instant().minus(window);
        while (!attempts.isEmpty() && attempts.peekFirst().isBefore(limit)) {
            attempts.pollFirst();
        }
    }

    private String key(Email email) {
        return email.getValue().toLowerCase(Locale.ROOT);
    }
}
