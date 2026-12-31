package com.carerelay.dto;

import com.carerelay.core.DoseWindow;
import com.carerelay.model.Dose;

/** A dose on the medicine round with its live status. */
public record DoseRow(Dose dose, DoseWindow.Status window, long minutesLate) {

    public String getLateText() {
        if (minutesLate <= 0) return "";
        long h = minutesLate / 60, m = minutesLate % 60;
        return (h > 0 ? h + "h " : "") + m + " min late";
    }
}
