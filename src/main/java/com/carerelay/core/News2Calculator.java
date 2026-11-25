package com.carerelay.core;

/**
 * Calculates the NEWS2 early warning score from one set of vitals.
 * Uses SpO2 Scale 1 (normal patients) as given in the Royal College of Physicians chart.
 */
public final class News2Calculator {

    public enum Risk { LOW, LOW_MEDIUM, MEDIUM, HIGH }

    private News2Calculator() { }

    public static int respiration(int perMin) {
        if (perMin <= 8) return 3;
        if (perMin <= 11) return 1;
        if (perMin <= 20) return 0;
        if (perMin <= 24) return 2;
        return 3;
    }

    public static int spo2(int percent) {
        if (percent <= 91) return 3;
        if (percent <= 93) return 2;
        if (percent <= 95) return 1;
        return 0;
    }

    public static int oxygen(boolean onOxygen) {
        return onOxygen ? 2 : 0;
    }

    public static int systolic(int mmHg) {
        if (mmHg <= 90) return 3;
        if (mmHg <= 100) return 2;
        if (mmHg <= 110) return 1;
        if (mmHg <= 219) return 0;
        return 3;
    }

    public static int pulse(int perMin) {
        if (perMin <= 40) return 3;
        if (perMin <= 50) return 1;
        if (perMin <= 90) return 0;
        if (perMin <= 110) return 1;
        if (perMin <= 130) return 2;
        return 3;
    }

    /** A = Alert scores 0; C, V, P, U (new confusion, voice, pain, unresponsive) score 3. */
    public static int consciousness(char acvpu) {
        return Character.toUpperCase(acvpu) == 'A' ? 0 : 3;
    }

    public static int temperature(double celsius) {
        if (celsius <= 35.0) return 3;
        if (celsius <= 36.0) return 1;
        if (celsius <= 38.0) return 0;
        if (celsius <= 39.0) return 1;
        return 2;
    }

    public static int total(Vitals v) {
        return respiration(v.respRate()) + spo2(v.spo2()) + oxygen(v.onOxygen())
                + systolic(v.systolicBp()) + pulse(v.pulse())
                + consciousness(v.consciousness()) + temperature(v.temperature());
    }

    /** True if any single reading scored 3 (a "red score"). */
    public static boolean hasRedScore(Vitals v) {
        return respiration(v.respRate()) == 3 || spo2(v.spo2()) == 3 || systolic(v.systolicBp()) == 3
                || pulse(v.pulse()) == 3 || consciousness(v.consciousness()) == 3
                || temperature(v.temperature()) == 3;
    }

    public static Risk risk(Vitals v) {
        int score = total(v);
        if (score >= 7) return Risk.HIGH;
        if (score >= 5) return Risk.MEDIUM;
        if (hasRedScore(v)) return Risk.LOW_MEDIUM;
        return Risk.LOW;
    }
}
