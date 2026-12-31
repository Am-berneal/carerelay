package com.carerelay.core;

import java.time.Duration;
import java.time.LocalDateTime;

/** Decides the status of a medicine dose from its scheduled time. */
public final class DoseWindow {

    public enum Status { UPCOMING, DUE, OVERDUE }

    public static final int WINDOW_MINUTES = 30;

    private DoseWindow() { }

    public static Status status(LocalDateTime scheduledAt, LocalDateTime now) {
        long minutes = Duration.between(scheduledAt, now).toMinutes();
        if (minutes < -WINDOW_MINUTES) return Status.UPCOMING;
        if (minutes <= WINDOW_MINUTES) return Status.DUE;
        return Status.OVERDUE;
    }

    public static long minutesLate(LocalDateTime scheduledAt, LocalDateTime now) {
        long late = Duration.between(scheduledAt, now).toMinutes() - WINDOW_MINUTES;
        return Math.max(0, late);
    }
}
