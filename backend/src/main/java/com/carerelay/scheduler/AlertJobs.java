package com.carerelay.scheduler;

import com.carerelay.core.DoseWindow;
import com.carerelay.model.AlertType;
import com.carerelay.model.Dose;
import com.carerelay.model.DoseStatus;
import com.carerelay.model.Severity;
import com.carerelay.repository.DoseRepository;
import com.carerelay.service.AlertService;
import com.carerelay.service.HandoffService;
import com.carerelay.service.WardClock;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Runs every minute and raises alerts nobody asked for: overdue doses and handoffs not acknowledged. */
@Component
public class AlertJobs {

    private static final DateTimeFormatter HM = DateTimeFormatter.ofPattern("HH:mm");

    private final DoseRepository doses;
    private final AlertService alerts;
    private final HandoffService handoffs;
    private final WardClock clock;

    public AlertJobs(DoseRepository doses, AlertService alerts, HandoffService handoffs, WardClock clock) {
        this.doses = doses;
        this.alerts = alerts;
        this.handoffs = handoffs;
        this.clock = clock;
    }

    @Scheduled(fixedDelay = 60_000, initialDelay = 5_000)
    @Transactional
    public void run() {
        LocalDateTime now = clock.now();
        for (Dose d : doses.findByStatusAndScheduledAtBefore(DoseStatus.DUE, now)) {
            if (d.getScheduledAt().isBefore(now.minusHours(4))) {
                d.setStatus(DoseStatus.MISSED);        // never given, now too late to give
            } else if (DoseWindow.status(d.getScheduledAt(), now) == DoseWindow.Status.OVERDUE) {
                alerts.raise(d.getPatient(), AlertType.OVERDUE_DOSE, Severity.WARNING,
                        d.getDrug() + " " + d.getStrength() + " (" + d.getScheduledAt().format(HM) + ") is overdue by "
                                + DoseWindow.minutesLate(d.getScheduledAt(), now) + " min.",
                        "DOSE-" + d.getId(),
                        d.getPatient().getAssignedNurse() == null ? null : d.getPatient().getAssignedNurse().getFullName());
            }
        }
        handoffs.escalateLate();
    }
}
