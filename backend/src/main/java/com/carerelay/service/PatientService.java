package com.carerelay.service;

import com.carerelay.core.DoseWindow;
import com.carerelay.dto.BedView;
import com.carerelay.model.*;
import com.carerelay.repository.DoseRepository;
import com.carerelay.repository.PatientRepository;
import com.carerelay.repository.VitalSignRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class PatientService {

    public static final int WARD_BEDS = 12;
    public static final String WARD_NAME = "Ward 3B - General Medicine";

    private final PatientRepository patients;
    private final VitalSignRepository vitals;
    private final DoseRepository doses;
    private final WardClock clock;

    public PatientService(PatientRepository patients, VitalSignRepository vitals, DoseRepository doses, WardClock clock) {
        this.patients = patients;
        this.vitals = vitals;
        this.doses = doses;
        this.clock = clock;
    }

    public Patient get(Long id) {
        return patients.findById(id).orElseThrow(() -> new NotFoundException("Patient not found"));
    }

    public List<Patient> all() {
        return patients.findByActiveTrueOrderByBedNo();
    }

    public List<Patient> assignedTo(AppUser nurse) {
        return patients.findByActiveTrueAndAssignedNurseOrderByBedNo(nurse);
    }

    public Optional<VitalSign> latest(Patient p) {
        return vitals.findFirstByPatientOrderByRecordedAtDesc(p);
    }

    public List<VitalSign> history(Patient p) {
        return vitals.findByPatientOrderByRecordedAtDesc(p);
    }

    /** All 12 beds of the ward, empty ones included, with the latest score of each patient. */
    public List<BedView> board(AppUser viewer) {
        LocalDateTime now = clock.now();
        Map<Integer, Patient> byBed = new HashMap<>();
        for (Patient p : all()) byBed.put(p.getBedNo(), p);

        // doses that are due or overdue right now, counted per patient
        Map<Long, Integer> due = new HashMap<>();
        for (Dose d : doses.findByScheduledAtBetweenOrderByScheduledAt(now.minusHours(12), now.plusMinutes(60))) {
            if (d.getStatus() == DoseStatus.DUE && DoseWindow.status(d.getScheduledAt(), now) != DoseWindow.Status.UPCOMING) {
                due.merge(d.getPatient().getId(), 1, Integer::sum);
            }
        }

        List<BedView> beds = new ArrayList<>();
        for (int bed = 1; bed <= WARD_BEDS; bed++) {
            Patient p = byBed.get(bed);
            if (p == null) {
                beds.add(new BedView(bed, null, null, null, null, 0, false));
                continue;
            }
            Optional<VitalSign> v = latest(p);
            boolean mine = p.getAssignedNurse() != null && viewer != null && p.getAssignedNurse().getId().equals(viewer.getId());
            beds.add(new BedView(bed, p, v.map(VitalSign::getNews2Score).orElse(null), v.map(VitalSign::getRisk).orElse(null),
                    v.map(x -> clock.ago(x.getRecordedAt())).orElse("no vitals"), due.getOrDefault(p.getId(), 0), mine));
        }
        return beds;
    }
}
