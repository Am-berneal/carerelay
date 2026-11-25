package com.carerelay.service;

import com.carerelay.core.ChartMath;
import com.carerelay.dto.BedView;
import com.carerelay.dto.RiskCount;
import com.carerelay.model.Handoff;
import com.carerelay.model.Role;
import com.carerelay.model.Severity;
import com.carerelay.repository.AlertRepository;
import com.carerelay.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** Numbers for the head nurse dashboard. */
@Service
public class DashboardService {

    public static final double DONUT_R = 54;

    private final PatientService patients;
    private final HandoffService handoffs;
    private final DoseService doses;
    private final AlertRepository alerts;
    private final UserRepository users;
    private final WardClock clock;

    public DashboardService(PatientService patients, HandoffService handoffs, DoseService doses,
                            AlertRepository alerts, UserRepository users, WardClock clock) {
        this.patients = patients;
        this.handoffs = handoffs;
        this.doses = doses;
        this.alerts = alerts;
        this.users = users;
        this.clock = clock;
    }

    public int onTimePercent() {
        List<Handoff> list = handoffs.recent();
        if (list.isEmpty()) return 100;
        long ok = list.stream().filter(handoffs::onTime).count();
        return (int) Math.round(ok * 100.0 / list.size());
    }

    public long criticalAlertsWeek() {
        return alerts.countBySeverityAndRaisedAtAfter(Severity.CRITICAL, clock.now().minusDays(7));
    }

    public long nursesOnDuty() {
        return patients.all().stream().map(p -> p.getAssignedNurse()).filter(n -> n != null && n.getRole() == Role.NURSE)
                .map(n -> n.getId()).distinct().count() + users.findByRoleOrderByFullName(Role.HEAD_NURSE).size();
    }

    /** Donut segments: stable, watch, critical. */
    public List<RiskCount> riskSplit() {
        Map<String, Long> counts = patients.board(null).stream().filter(b -> !b.isEmpty())
                .collect(Collectors.groupingBy(BedView::getLevel, Collectors.counting()));
        int total = counts.values().stream().mapToInt(Long::intValue).sum();
        List<RiskCount> out = new ArrayList<>();
        double offset = 0;
        for (String[] s : new String[][]{{"Stable", "green"}, {"Watch", "amber"}, {"Critical", "red"}}) {
            int n = counts.getOrDefault(s[1], 0L).intValue();
            double dash = ChartMath.arc(n, total, DONUT_R);
            out.add(new RiskCount(s[0], s[1], n, dash, offset));
            offset += dash;
        }
        return out;
    }

    public long missedToday() { return doses.missedToday(); }
}
