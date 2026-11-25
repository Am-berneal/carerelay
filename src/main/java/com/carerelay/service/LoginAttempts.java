package com.carerelay.service;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Locks an account for 15 minutes after 5 wrong passwords in a row. */
@Component
public class LoginAttempts {

    public static final int MAX_TRIES = 5;
    public static final int LOCK_MINUTES = 15;

    private final Map<String, Integer> failures = new ConcurrentHashMap<>();
    private final Map<String, LocalDateTime> lockedUntil = new ConcurrentHashMap<>();
    private final WardClock clock;

    public LoginAttempts(WardClock clock) {
        this.clock = clock;
    }

    /** Records a failure and returns how many tries are left. */
    public int failed(String email) {
        String key = email.toLowerCase().trim();
        int count = failures.merge(key, 1, Integer::sum);
        if (count >= MAX_TRIES) {
            lockedUntil.put(key, clock.now().plusMinutes(LOCK_MINUTES));
            failures.remove(key);
            return 0;
        }
        return MAX_TRIES - count;
    }

    public void succeeded(String email) {
        failures.remove(email.toLowerCase().trim());
    }

    public boolean isLocked(String email) {
        LocalDateTime until = lockedUntil.get(email.toLowerCase().trim());
        return until != null && until.isAfter(clock.now());
    }
}
