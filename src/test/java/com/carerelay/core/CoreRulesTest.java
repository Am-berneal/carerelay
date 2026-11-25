package com.carerelay.core;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests for the ward rules: NEWS2 score, dose timing, handoff deadlines, wrong input and SBAR. */
class CoreRulesTest {

    @Test
    void stablePatientScoresZero() {
        Vitals v = new Vitals(16, 97, false, 124, 78, 'A', 36.8);
        assertEquals(0, News2Calculator.total(v));
        assertEquals(News2Calculator.Risk.LOW, News2Calculator.risk(v));
    }

    @Test
    void feverAndFastBreathingIsMediumRisk() {
        Vitals v = new Vitals(22, 94, false, 108, 96, 'A', 38.4);
        assertEquals(6, News2Calculator.total(v));
        assertEquals(News2Calculator.Risk.MEDIUM, News2Calculator.risk(v));
    }

    @Test
    void verySickPatientIsHighRisk() {
        Vitals v = new Vitals(26, 90, true, 88, 124, 'C', 39.4);
        assertEquals(18, News2Calculator.total(v));
        assertEquals(News2Calculator.Risk.HIGH, News2Calculator.risk(v));
    }

    @Test
    void oneReadingOfThreeIsLowMedium() {
        Vitals v = new Vitals(16, 97, false, 124, 38, 'A', 36.8);
        assertEquals(3, News2Calculator.total(v));
        assertEquals(News2Calculator.Risk.LOW_MEDIUM, News2Calculator.risk(v));
    }

    @Test
    void oxygenAddsTwoPoints() {
        assertEquals(2, News2Calculator.total(new Vitals(18, 96, true, 120, 80, 'A', 37.0)));
    }

    @Test
    void doseWindow() {
        LocalDateTime due = LocalDateTime.of(2026, 11, 25, 14, 0);
        assertEquals(DoseWindow.Status.UPCOMING, DoseWindow.status(due, due.minusMinutes(40)));
        assertEquals(DoseWindow.Status.DUE, DoseWindow.status(due, due.minusMinutes(15)));
        assertEquals(DoseWindow.Status.DUE, DoseWindow.status(due, due.plusMinutes(30)));
        assertEquals(DoseWindow.Status.OVERDUE, DoseWindow.status(due, due.plusMinutes(50)));
        assertEquals(20, DoseWindow.minutesLate(due, due.plusMinutes(50)));
    }

    @Test
    void handoffRules() {
        LocalDateTime end = LocalDateTime.of(2026, 11, 25, 14, 0);
        assertFalse(HandoffRules.canStart(end, end.minusMinutes(40)));
        assertTrue(HandoffRules.canStart(end, end.minusMinutes(25)));
        assertTrue(HandoffRules.isLateSubmit(end, end.plusMinutes(10)));
        assertTrue(HandoffRules.needsEscalation(end, null, end.plusMinutes(40)));
        assertFalse(HandoffRules.needsEscalation(end, end.plusMinutes(12), end.plusMinutes(40)));
    }

    @Test
    void wrongInputIsRejected() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class, () -> new Vitals(16, 120, false, 124, 78, 'A', 36.8));
        assertEquals("SpO2 must be between 50 and 100", e.getMessage());
        assertEquals("Temperature must be between 30.0 and 45.0 C",
                assertThrows(IllegalArgumentException.class, () -> new Vitals(16, 97, false, 124, 78, 'A', 98.6)).getMessage());
        assertEquals(2, Vitals.problems(16, 120, 124, 78, 'A', 98.6).size());
    }

    @Test
    void sbarIsFilledFromTheShift() {
        SbarBuilder.Sbar s = SbarBuilder.build("Ramesh Kumar", 64, 'M', "7", "pneumonia", "Penicillin", 3,
                new Vitals(22, 94, true, 112, 96, 'A', 38.2), List.of("Paracetamol 500 mg at 12:00"),
                List.of("Recheck SpO2 at 14:30"));
        assertEquals("Ramesh Kumar, 64 M, Bed 7. NEWS2 rose from 3 to 7 (HIGH risk).", s.situation());
        assertTrue(s.assessment().contains("Not given: Paracetamol"));
    }

    @Test
    void shiftsFollowTheClock() {
        assertEquals(Shift.MORNING, Shift.at(LocalDateTime.of(2026, 11, 25, 9, 0)));
        assertEquals(Shift.EVENING, Shift.at(LocalDateTime.of(2026, 11, 25, 15, 0)));
        assertEquals(Shift.NIGHT, Shift.at(LocalDateTime.of(2026, 11, 26, 2, 0)));
        assertEquals(LocalDateTime.of(2026, 11, 25, 20, 0), Shift.startOf(LocalDateTime.of(2026, 11, 26, 2, 0)));
        assertEquals(LocalDateTime.of(2026, 11, 26, 8, 0), Shift.endOf(LocalDateTime.of(2026, 11, 26, 2, 0)));
    }
}
