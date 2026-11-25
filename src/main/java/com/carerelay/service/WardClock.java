package com.carerelay.service;

import com.carerelay.core.Shift;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;

/** The time on the ward (India time), used everywhere instead of the server clock. */
@Component
public class WardClock {

    private final ZoneId zone;

    public WardClock(@Value("${app.zone:Asia/Kolkata}") String zone) {
        this.zone = ZoneId.of(zone);
    }

    public LocalDateTime now() {
        return LocalDateTime.now(zone).withNano(0);
    }

    public Shift shift() {
        return Shift.at(now());
    }

    public LocalDateTime shiftStart() {
        return Shift.startOf(now());
    }

    public LocalDateTime shiftEnd() {
        return Shift.endOf(now());
    }

    /** "35 min ago", "2 h ago". */
    public String ago(LocalDateTime time) {
        if (time == null) return "never";
        long min = Math.max(0, Duration.between(time, now()).toMinutes());
        if (min < 1) return "just now";
        if (min < 60) return min + " min ago";
        long h = min / 60;
        return h < 24 ? h + " h ago" : (h / 24) + " d ago";
    }

    /** Minutes left in the current shift. */
    public long minutesLeft() {
        return Math.max(0, Duration.between(now(), shiftEnd()).toMinutes());
    }

    /** How much of the shift is over, 0 to 100. */
    public int shiftProgress() {
        long total = Duration.between(shiftStart(), shiftEnd()).toMinutes();
        long done = Duration.between(shiftStart(), now()).toMinutes();
        return (int) Math.min(100, Math.max(0, done * 100 / total));
    }
}
