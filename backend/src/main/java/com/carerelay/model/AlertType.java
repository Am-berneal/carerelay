package com.carerelay.model;

public enum AlertType {
    HIGH_SCORE("High NEWS2 score"), OVERDUE_DOSE("Overdue dose"),
    HANDOFF_NOT_ACKNOWLEDGED("Handoff not acknowledged"), LATE_HANDOFF("Late handoff");

    private final String label;
    AlertType(String label) { this.label = label; }
    public String getLabel() { return label; }
}
