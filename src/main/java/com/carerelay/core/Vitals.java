package com.carerelay.core;

import java.util.LinkedHashMap;
import java.util.Map;

/** One set of bedside readings. Throws an exception if a value is impossible. */
public record Vitals(int respRate, int spo2, boolean onOxygen, int systolicBp,
                     int pulse, char consciousness, double temperature) {

    public Vitals {
        Map<String, String> problems = problems(respRate, spo2, systolicBp, pulse, consciousness, temperature);
        if (!problems.isEmpty()) throw new IllegalArgumentException(problems.values().iterator().next());
    }

    /** Every wrong field with its message, so the form can show all of them at once. */
    public static Map<String, String> problems(int respRate, int spo2, int systolicBp, int pulse,
                                               char consciousness, double temperature) {
        Map<String, String> p = new LinkedHashMap<>();
        if (respRate < 0 || respRate > 80) p.put("respRate", "Respiration rate must be between 0 and 80");
        if (spo2 < 50 || spo2 > 100) p.put("spo2", "SpO2 must be between 50 and 100");
        if (systolicBp < 40 || systolicBp > 300) p.put("systolicBp", "Systolic BP must be between 40 and 300");
        if (pulse < 20 || pulse > 250) p.put("pulse", "Pulse must be between 20 and 250");
        if ("ACVPU".indexOf(Character.toUpperCase(consciousness)) < 0)
            p.put("consciousness", "Consciousness must be one of A, C, V, P, U");
        if (temperature < 30.0 || temperature > 45.0)
            p.put("temperature", "Temperature must be between 30.0 and 45.0 C");
        return p;
    }
}
