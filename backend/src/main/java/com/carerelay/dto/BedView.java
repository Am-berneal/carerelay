package com.carerelay.dto;

import com.carerelay.core.News2Calculator;
import com.carerelay.model.Patient;

/** One bed card on the ward board. patient is null for an empty bed. */
public record BedView(int bedNo, Patient patient, Integer score, News2Calculator.Risk risk, String vitalsAgo,
                      int dosesDue, boolean mine) {

    public boolean isEmpty() { return patient == null; }

    /** green / amber / red, used for colours and filters. */
    public String getLevel() {
        if (risk == null) return "none";
        return switch (risk) {
            case HIGH -> "red";
            case MEDIUM, LOW_MEDIUM -> "amber";
            case LOW -> "green";
        };
    }

    public String getStatusLabel() {
        return switch (getLevel()) {
            case "red" -> "Critical";
            case "amber" -> "Watch";
            case "green" -> "Stable";
            default -> "No vitals";
        };
    }
}
