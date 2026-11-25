package com.carerelay.core;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** The three nursing shifts of a ward day. */
public enum Shift {
    MORNING("Morning", LocalTime.of(8, 0), LocalTime.of(14, 0)),
    EVENING("Evening", LocalTime.of(14, 0), LocalTime.of(20, 0)),
    NIGHT("Night", LocalTime.of(20, 0), LocalTime.of(8, 0));

    private final String label;
    private final LocalTime start;
    private final LocalTime end;

    Shift(String label, LocalTime start, LocalTime end) {
        this.label = label;
        this.start = start;
        this.end = end;
    }

    public String getLabel() { return label; }
    public LocalTime getStart() { return start; }
    public LocalTime getEnd() { return end; }

    public String getHours() { return start + " - " + end; }

    public Shift next() {
        return switch (this) {
            case MORNING -> EVENING;
            case EVENING -> NIGHT;
            case NIGHT -> MORNING;
        };
    }

    /** Which shift a moment falls in. */
    public static Shift at(LocalDateTime time) {
        LocalTime t = time.toLocalTime();
        if (!t.isBefore(MORNING.start) && t.isBefore(MORNING.end)) return MORNING;
        if (!t.isBefore(EVENING.start) && t.isBefore(EVENING.end)) return EVENING;
        return NIGHT;
    }

    /** Start of the shift that contains the given moment. */
    public static LocalDateTime startOf(LocalDateTime time) {
        Shift s = at(time);
        LocalDate day = time.toLocalDate();
        if (s == NIGHT && time.toLocalTime().isBefore(MORNING.start)) day = day.minusDays(1);
        return LocalDateTime.of(day, s.start);
    }

    /** End of the shift that contains the given moment. */
    public static LocalDateTime endOf(LocalDateTime time) {
        Shift s = at(time);
        LocalDateTime start = startOf(time);
        return s == NIGHT ? start.plusHours(12) : start.plusHours(6);
    }
}
