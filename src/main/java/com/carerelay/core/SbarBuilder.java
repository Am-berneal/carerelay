package com.carerelay.core;

import java.util.List;

/** Builds the four SBAR parts of a handoff from data recorded during the shift. */
public final class SbarBuilder {

    public record Sbar(String situation, String background, String assessment, String recommendation) { }

    private SbarBuilder() { }

    public static Sbar build(String name, int age, char gender, String bed, String diagnosis, String allergies,
                             int previousScore, Vitals latest, List<String> dosesMissed, List<String> pending) {
        int score = News2Calculator.total(latest);
        String trend = score > previousScore ? "rose from " + previousScore + " to " + score
                : score < previousScore ? "fell from " + previousScore + " to " + score
                : "steady at " + score;
        String situation = name + ", " + age + " " + gender + ", Bed " + bed + ". NEWS2 " + trend
                + " (" + News2Calculator.risk(latest) + " risk).";
        String background = "Admitted with " + diagnosis + ". Allergies: "
                + (allergies == null || allergies.isBlank() ? "none known" : allergies) + ".";
        String assessment = "Last vitals: RR " + latest.respRate() + ", SpO2 " + latest.spo2() + "%"
                + (latest.onOxygen() ? " on oxygen" : " on air") + ", BP " + latest.systolicBp()
                + ", pulse " + latest.pulse() + ", temp " + latest.temperature() + " C."
                + (dosesMissed.isEmpty() ? " All doses given." : " Not given: " + String.join(", ", dosesMissed) + ".");
        String recommendation = pending.isEmpty() ? "Continue routine care."
                : String.join("; ", pending) + ".";
        return new Sbar(situation, background, assessment, recommendation);
    }
}
