package com.carerelay.service;

import com.carerelay.core.DoseWindow;
import com.carerelay.dto.DoseRow;
import com.carerelay.dto.ShiftBar;
import com.carerelay.core.Shift;
import com.carerelay.model.*;
import com.carerelay.repository.DoseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.TextStyle;
import java.util.*;

@Service
public class DoseService {

    public static final List<String> SKIP_REASONS =
            List.of("Patient refused", "Nil by mouth", "Medicine not available", "Held by doctor");

    private final DoseRepository doses;
    private final WardClock clock;
    private final AuditService audit;

    public DoseService(DoseRepository doses, WardClock clock, AuditService audit) {
        this.doses = doses;
        this.clock = clock;
        this.audit = audit;
    }

    /** Doses still to give, grouped as OVERDUE, DUE and UPCOMING (next 90 minutes). */
    public Map<DoseWindow.Status, List<DoseRow>> round() {
        LocalDateTime now = clock.now();
        Map<DoseWindow.Status, List<DoseRow>> groups = new EnumMap<>(DoseWindow.Status.class);
        for (DoseWindow.Status s : DoseWindow.Status.values()) groups.put(s, new ArrayList<>());
        for (Dose d : doses.findByScheduledAtBetweenOrderByScheduledAt(now.minusHours(12), now.plusMinutes(90))) {
            if (d.getStatus() != DoseStatus.DUE) continue;
            DoseWindow.Status w = DoseWindow.status(d.getScheduledAt(), now);
            groups.get(w).add(new DoseRow(d, w, DoseWindow.minutesLate(d.getScheduledAt(), now)));
        }
        return groups;
    }

    /** {given, total} for doses scheduled in the current shift. */
    public int[] shiftProgress() {
        int given = 0, total = 0;
        for (Dose d : doses.findByScheduledAtBetweenOrderByScheduledAt(clock.shiftStart(), clock.shiftEnd())) {
            total++;
            if (d.getStatus() == DoseStatus.GIVEN || d.getStatus() == DoseStatus.SKIPPED) given++;
        }
        return new int[]{given, total};
    }

    public List<Dose> forPatientToday(Patient p) {
        LocalDateTime now = clock.now();
        return doses.findByPatientAndScheduledAtBetweenOrderByScheduledAt(p, now.minusHours(12), now.plusHours(12));
    }

    @Transactional
    public Dose give(Long id, AppUser nurse) {
        Dose d = doses.lockById(id).orElseThrow(() -> new NotFoundException("Dose not found"));
        if (d.getStatus() != DoseStatus.DUE)
            throw new CareException(d.getDrug() + " for Bed " + d.getPatient().getBedNo() + " was already marked "
                    + d.getStatus().name().toLowerCase() + (d.getGivenBy() != null ? " by " + d.getGivenBy().getFullName() : "") + ".");
        if (DoseWindow.status(d.getScheduledAt(), clock.now()) == DoseWindow.Status.UPCOMING)
            throw new CareException(d.getDrug() + " is not due yet. It can be given from 30 minutes before its time.");
        d.markGiven(nurse, clock.now());
        audit.log(nurse.getFullName(), "GIVE_DOSE", "Bed " + d.getPatient().getBedNo(), d.getDrug() + " " + d.getStrength());
        return d;
    }

    @Transactional
    public Dose skip(Long id, AppUser nurse, String reason, String note) {
        if (reason == null || !SKIP_REASONS.contains(reason))
            throw new CareException("Please choose a reason for skipping this dose.");
        Dose d = doses.lockById(id).orElseThrow(() -> new NotFoundException("Dose not found"));
        if (d.getStatus() != DoseStatus.DUE)
            throw new CareException("This dose was already marked " + d.getStatus().name().toLowerCase() + ".");
        d.markSkipped(nurse, clock.now(), reason, note);
        audit.log(nurse.getFullName(), "SKIP_DOSE", "Bed " + d.getPatient().getBedNo(), d.getDrug() + ": " + reason);
        return d;
    }

    public long missedToday() {
        LocalDateTime dayStart = clock.now().toLocalDate().atStartOfDay();
        return doses.findByStatusInAndScheduledAtBetween(List.of(DoseStatus.SKIPPED, DoseStatus.MISSED), dayStart, clock.now()).size();
    }

    /** Skipped and missed doses for the last 7 days, split by shift. */
    public List<ShiftBar> missedByShift() {
        LocalDate today = clock.now().toLocalDate();
        LocalDateTime from = today.minusDays(6).atStartOfDay();
        Map<LocalDate, int[]> counts = new TreeMap<>();
        for (int i = 6; i >= 0; i--) counts.put(today.minusDays(i), new int[3]);
        for (Dose d : doses.findByStatusInAndScheduledAtBetween(List.of(DoseStatus.SKIPPED, DoseStatus.MISSED), from, clock.now())) {
            int[] c = counts.get(d.getScheduledAt().toLocalDate());
            if (c != null) c[Shift.at(d.getScheduledAt()).ordinal()]++;
        }
        List<ShiftBar> bars = new ArrayList<>();
        counts.forEach((day, c) -> bars.add(new ShiftBar(day.getDayOfWeek().getDisplayName(TextStyle.SHORT, Locale.ENGLISH), c[0], c[1], c[2])));
        return bars;
    }
}
