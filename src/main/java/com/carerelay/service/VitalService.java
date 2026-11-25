package com.carerelay.service;

import com.carerelay.core.Vitals;
import com.carerelay.dto.VitalsForm;
import com.carerelay.model.AppUser;
import com.carerelay.model.Patient;
import com.carerelay.model.VitalSign;
import com.carerelay.repository.VitalSignRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
public class VitalService {

    private final VitalSignRepository vitals;
    private final AlertService alerts;
    private final AuditService audit;
    private final WardClock clock;

    public VitalService(VitalSignRepository vitals, AlertService alerts, AuditService audit, WardClock clock) {
        this.vitals = vitals;
        this.alerts = alerts;
        this.audit = audit;
        this.clock = clock;
    }

    /** Field name to message for every reading that is out of range (empty map = all fine). */
    public Map<String, String> check(VitalsForm f) {
        char c = f.getConsciousness() == null || f.getConsciousness().isBlank() ? '?' : f.getConsciousness().charAt(0);
        return Vitals.problems(f.getRespRate(), f.getSpo2(), f.getSystolicBp(), f.getPulse(), c, f.getTemperature());
    }

    @Transactional
    public VitalSign record(Patient p, VitalsForm f, AppUser nurse) {
        Vitals v = new Vitals(f.getRespRate(), f.getSpo2(), f.isOnOxygen(), f.getSystolicBp(), f.getPulse(),
                f.getConsciousness().charAt(0), f.getTemperature());
        VitalSign saved = vitals.save(new VitalSign(p, nurse, v, clock.now()));
        alerts.checkScore(p, saved);
        audit.log(nurse.getFullName(), "RECORD_VITALS", "Bed " + p.getBedNo(),
                "NEWS2 " + saved.getNews2Score() + " (" + saved.getRisk() + ")");
        return saved;
    }
}
