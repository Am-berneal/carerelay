package com.carerelay.service;

import com.carerelay.core.News2Calculator;
import com.carerelay.model.*;
import com.carerelay.repository.AlertRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Raises and resolves ward alerts. */
@Service
public class AlertService {

    private final AlertRepository alerts;
    private final WardClock clock;
    private final AuditService audit;

    public AlertService(AlertRepository alerts, WardClock clock, AuditService audit) {
        this.alerts = alerts;
        this.clock = clock;
        this.audit = audit;
    }

    /** Called after every vitals entry. Raises an alert for medium and high risk. */
    public void checkScore(Patient p, VitalSign v) {
        News2Calculator.Risk risk = v.getRisk();
        if (risk == News2Calculator.Risk.LOW) return;
        Severity sev = risk == News2Calculator.Risk.HIGH ? Severity.CRITICAL : Severity.WARNING;
        String action = switch (risk) {
            case HIGH -> "Emergency review needed. Doctor and head nurse alerted.";
            case MEDIUM -> "Urgent review by nurse and doctor.";
            default -> "One reading scored 3. Assigned nurse to recheck.";
        };
        raise(p, AlertType.HIGH_SCORE, sev, "NEWS2 score " + v.getNews2Score() + ". " + action,
                "VIT-" + v.getId(), v.getRecordedBy() == null ? null : v.getRecordedBy().getFullName());
    }

    public Alert raise(Patient p, AlertType type, Severity sev, String msg, String refKey, String owner) {
        if (refKey != null && alerts.existsByRefKey(refKey)) return null;
        return alerts.save(new Alert(p, type, sev, msg, refKey, owner, clock.now()));
    }

    public List<Alert> open() { return alerts.findByResolvedAtIsNullOrderByRaisedAtDesc(); }
    public List<Alert> resolved() { return alerts.findByResolvedAtIsNotNullOrderByRaisedAtDesc(); }
    public List<Alert> all() { return alerts.findAllByOrderByRaisedAtDesc(); }
    public long openCount() { return alerts.countByResolvedAtIsNull(); }

    @Transactional
    public void resolve(Long id, AppUser by, String resolution) {
        Alert a = alerts.findById(id).orElseThrow(() -> new NotFoundException("Alert not found"));
        if (!a.isOpen()) throw new CareException("This alert was already resolved by " + a.getResolvedBy() + ".");
        String text = resolution == null || resolution.isBlank() ? "Checked and resolved" : resolution.strip();
        a.resolve(by.getFullName(), text, clock.now());
        audit.log(by.getFullName(), "RESOLVE_ALERT", "Alert #" + id, text);
    }
}
