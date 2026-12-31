package com.carerelay.core;

import java.util.ArrayList;
import java.util.List;

/**
 * Writes a short plain summary of a handoff when the Gemini API is not available.
 * It picks the most important facts so the next nurse can read them in a few seconds.
 */
public final class SummaryWriter {

    private SummaryWriter() { }

    public static String summarise(String name, int score, News2Calculator.Risk risk, int previousScore,
                                   List<String> dosesMissed, List<String> pending, String nurseNotes) {
        List<String> parts = new ArrayList<>();
        String first = name + " is " + switch (risk) {
            case HIGH -> "high risk";
            case MEDIUM -> "medium risk";
            case LOW_MEDIUM -> "low to medium risk";
            case LOW -> "stable";
        };
        if (score > previousScore) first += ", score going up (" + previousScore + " to " + score + ")";
        else if (score < previousScore) first += ", score improving (" + previousScore + " to " + score + ")";
        parts.add(first + ".");
        if (!dosesMissed.isEmpty()) parts.add(dosesMissed.size() + " dose(s) not given this shift.");
        if (!pending.isEmpty()) parts.add("First task: " + pending.get(0) + ".");
        if (nurseNotes != null && !nurseNotes.isBlank()) {
            String note = nurseNotes.strip();
            parts.add("Nurse note: " + (note.length() > 90 ? note.substring(0, 90) + "..." : note));
        }
        return String.join(" ", parts);
    }
}
