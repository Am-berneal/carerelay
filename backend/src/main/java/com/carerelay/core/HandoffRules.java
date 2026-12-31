package com.carerelay.core;

import java.time.LocalDateTime;

/** Time rules for a shift handoff. */
public final class HandoffRules {

    public static final int OPENS_BEFORE_END_MIN = 30;
    public static final int ACK_DEADLINE_MIN = 30;

    private HandoffRules() { }

    /** The outgoing nurse can start the handoff 30 minutes before the shift ends. */
    public static boolean canStart(LocalDateTime shiftEnd, LocalDateTime now) {
        return !now.isBefore(shiftEnd.minusMinutes(OPENS_BEFORE_END_MIN));
    }

    /** Submitted after the shift ended = late. */
    public static boolean isLateSubmit(LocalDateTime shiftEnd, LocalDateTime submittedAt) {
        return submittedAt.isAfter(shiftEnd);
    }

    /** True when the head nurse must be alerted because no acknowledgement came in time. */
    public static boolean needsEscalation(LocalDateTime nextShiftStart, LocalDateTime acknowledgedAt, LocalDateTime now) {
        return acknowledgedAt == null && now.isAfter(nextShiftStart.plusMinutes(ACK_DEADLINE_MIN));
    }
}
