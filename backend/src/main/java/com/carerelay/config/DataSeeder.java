package com.carerelay.config;

import com.carerelay.core.Shift;
import com.carerelay.core.Vitals;
import com.carerelay.model.*;
import com.carerelay.repository.*;
import com.carerelay.service.AlertService;
import com.carerelay.service.AuditService;
import com.carerelay.service.HandoffService;
import com.carerelay.service.WardClock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Fills the database with a demo ward (Ward 3B, 12 beds) every time the app starts.
 * All times are set relative to "now", so the ward always looks like a live shift.
 * Every login uses the password care123.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    public static final String DEMO_PASSWORD = "care123";

    private final UserRepository users;
    private final PatientRepository patients;
    private final VitalSignRepository vitals;
    private final DoseRepository doses;
    private final HandoffRepository handoffs;
    private final HandoffService handoffService;
    private final AlertService alerts;
    private final AuditService audit;
    private final PasswordEncoder encoder;
    private final WardClock clock;
    private final boolean enabled;

    public DataSeeder(UserRepository users, PatientRepository patients, VitalSignRepository vitals, DoseRepository doses,
                      HandoffRepository handoffs, HandoffService handoffService, AlertService alerts, AuditService audit,
                      PasswordEncoder encoder, WardClock clock, @Value("${app.seed-demo-data:true}") boolean enabled) {
        this.users = users;
        this.patients = patients;
        this.vitals = vitals;
        this.doses = doses;
        this.handoffs = handoffs;
        this.handoffService = handoffService;
        this.alerts = alerts;
        this.audit = audit;
        this.encoder = encoder;
        this.clock = clock;
        this.enabled = enabled;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (!enabled || users.count() > 0) return;
        LocalDateTime now = clock.now();

        // ---------- staff ----------
        String pw = encoder.encode(DEMO_PASSWORD);
        AppUser anjali = user("Anjali Verma", "anjali@carerelay.in", pw, Role.NURSE, "Staff Nurse", "98140 11223");
        AppUser priya = user("Priya Sharma", "priya@carerelay.in", pw, Role.NURSE, "Staff Nurse", "98761 22334");
        AppUser neha = user("Neha Joshi", "neha@carerelay.in", pw, Role.NURSE, "Staff Nurse", "99150 33445");
        AppUser rohit = user("Rohit Bansal", "rohit@carerelay.in", pw, Role.NURSE, "Staff Nurse", "98880 44556");
        AppUser simran = user("Simran Gill", "simran@carerelay.in", pw, Role.NURSE, "Staff Nurse", "97800 55667");
        user("Pooja Thakur", "pooja@carerelay.in", pw, Role.NURSE, "Staff Nurse", "98720 66778");
        AppUser kuldeep = user("Kuldeep Saini", "kuldeep@carerelay.in", pw, Role.HEAD_NURSE, "Head Nurse", "98150 77889");
        AppUser mehta = user("Dr. S. Mehta", "mehta@carerelay.in", pw, Role.DOCTOR, "Consultant Physician", "98140 88990");
        user("Harjot Kaur", "admin@carerelay.in", pw, Role.ADMIN, "Ward Administrator", "0172 2755000");

        // ---------- patients (bed 6 is empty) ----------
        String dr = mehta.getFullName();
        Patient sunita = patient("240311", "Sunita Devi", 58, "F", 1, "Diabetes, foot ulcer", "None", 4, dr, anjali);
        Patient harpreet = patient("240312", "Harpreet Singh", 45, "M", 2, "Typhoid fever", "None", 3, dr, neha);
        Patient irfan = patient("240313", "Mohd. Irfan", 71, "M", 3, "COPD flare-up", "Sulfa drugs", 2, dr, anjali);
        Patient kavita = patient("240314", "Kavita Rani", 33, "F", 4, "Dengue", "None", 2, dr, anjali);
        Patient rajesh = patient("240315", "Rajesh Sharma", 62, "M", 5, "Heart failure", "None", 5, dr, neha);
        Patient ramesh = patient("240317", "Ramesh Kumar", 64, "M", 7, "Pneumonia", "Penicillin", 3, dr, anjali);
        Patient gurpreet = patient("240318", "Gurpreet Kaur", 28, "F", 8, "Appendix surgery, day 2", "None", 2, dr, neha);
        Patient anil = patient("240319", "Anil Verma", 55, "M", 9, "Liver cirrhosis", "None", 6, dr, neha);
        Patient meena = patient("240320", "Meena Kumari", 67, "F", 10, "Stroke recovery", "Aspirin sensitivity (mild)", 7, dr, anjali);
        Patient vikas = patient("240321", "Vikas Mehra", 39, "M", 11, "Kidney stones", "None", 1, dr, neha);
        Patient baljit = patient("240322", "Baljit Kaur", 74, "F", 12, "Urinary infection", "Nitrofurantoin rash (2019)", 1, dr, anjali);
        ramesh.setNotes("Chest X-ray report awaited");
        baljit.setNotes("Blood culture sent; Dr. Mehta to review at the start of next shift");

        // ---------- vitals: three older readings, then the latest ----------
        vitalsTrend(ramesh, anjali, now, 10, new Vitals(16, 97, false, 124, 80, 'A', 37.0), new Vitals(16, 95, false, 122, 84, 'A', 37.2),
                new Vitals(21, 95, false, 118, 88, 'A', 37.6), new Vitals(22, 94, true, 112, 96, 'A', 38.2));
        vitalsTrend(baljit, anjali, now, 5, new Vitals(16, 97, false, 128, 84, 'A', 37.4), new Vitals(18, 96, false, 112, 96, 'A', 38.0),
                new Vitals(18, 96, false, 104, 108, 'A', 38.4), new Vitals(18, 96, false, 96, 118, 'C', 38.9));
        simple(sunita, anjali, now, 35, new Vitals(18, 95, false, 118, 92, 'A', 37.4));
        simple(harpreet, neha, now, 60, new Vitals(21, 96, false, 112, 96, 'A', 38.3));
        simple(irfan, anjali, now, 20, new Vitals(22, 94, false, 108, 88, 'A', 38.2));
        simple(kavita, anjali, now, 40, new Vitals(20, 95, false, 104, 98, 'A', 37.8));
        simple(rajesh, neha, now, 50, new Vitals(18, 96, false, 116, 92, 'A', 37.0));
        simple(gurpreet, neha, now, 65, new Vitals(16, 98, false, 124, 76, 'A', 36.9));
        simple(anil, neha, now, 45, new Vitals(18, 95, false, 122, 94, 'A', 37.2));
        simple(meena, anjali, now, 25, new Vitals(21, 94, false, 104, 104, 'A', 38.6));
        simple(vikas, neha, now, 70, new Vitals(16, 97, false, 128, 94, 'A', 37.1));

        // ---------- medicines ----------
        dose(harpreet, "Paracetamol", "500 mg", "Oral", now.minusMinutes(100), null, null);
        dose(harpreet, "Azithromycin", "500 mg", "Oral", now.minusHours(3), DoseStatus.GIVEN, neha);
        dose(meena, "Aspirin", "75 mg", "Oral", now.minusMinutes(40), null, null);
        dose(meena, "Atorvastatin", "20 mg", "Oral", now.minusHours(3).minusMinutes(20), DoseStatus.GIVEN, anjali);
        dose(ramesh, "Ceftriaxone", "1 g", "IV", now.plusMinutes(5), null, null);
        Dose skipped = dose(ramesh, "Paracetamol", "500 mg", "Oral", now.minusMinutes(80), null, null);
        skipped.markSkipped(anjali, now.minusMinutes(70), "Patient refused", "Patient asleep, fever settled");
        dose(ramesh, "Salbutamol", "2.5 mg", "Nebuliser", now.plusHours(3), null, null);
        dose(irfan, "Salbutamol", "2.5 mg", "Nebuliser", now.minusMinutes(10), null, null);
        dose(irfan, "Prednisolone", "40 mg", "Oral", now.minusHours(3), DoseStatus.GIVEN, anjali);
        dose(sunita, "Insulin (regular)", "8 units", "Injection", now.plusMinutes(15), null, null);
        dose(sunita, "Metformin", "500 mg", "Oral", now.minusHours(2).minusMinutes(30), DoseStatus.GIVEN, anjali);
        dose(kavita, "Paracetamol", "650 mg", "Oral", now.minusMinutes(20), null, null);
        dose(kavita, "ORS", "200 ml", "Oral", now.minusHours(2), DoseStatus.GIVEN, anjali);
        dose(baljit, "Paracetamol", "1 g", "IV", now.plusMinutes(45), null, null);
        dose(baljit, "Meropenem", "1 g", "IV", now.plusMinutes(70), null, null);
        dose(rajesh, "Furosemide", "40 mg", "Oral", now.plusMinutes(55), null, null);
        dose(rajesh, "Digoxin", "0.25 mg", "Oral", now.minusHours(2), DoseStatus.GIVEN, neha);
        dose(gurpreet, "Pantoprazole", "40 mg", "IV", now.minusHours(1).minusMinutes(40), DoseStatus.GIVEN, neha);
        dose(gurpreet, "Tramadol", "50 mg", "Oral", now.plusHours(3), null, null);
        dose(anil, "Lactulose", "15 ml", "Oral", now.minusHours(2).minusMinutes(10), DoseStatus.GIVEN, neha);
        dose(anil, "Propranolol", "40 mg", "Oral", now.plusHours(2), null, null);
        dose(vikas, "Tamsulosin", "0.4 mg", "Oral", now.plusHours(5), null, null);
        dose(vikas, "Diclofenac", "50 mg", "Oral", now.minusHours(1), DoseStatus.GIVEN, neha);

        // missed / skipped doses of the last 6 days for the dashboard chart (morning, evening, night)
        int[][] past = {{2, 1, 3}, {1, 0, 2}, {3, 1, 4}, {0, 1, 2}, {2, 2, 3}, {1, 0, 1}};
        Patient[] rota = {harpreet, meena, anil, rajesh, sunita, irfan, vikas};
        int k = 0;
        for (int day = 6; day >= 1; day--) {
            int[] c = past[6 - day];
            int[] hours = {10, 16, 22};
            for (int s = 0; s < 3; s++) {
                for (int i = 0; i < c[s]; i++) {
                    Patient p = rota[k++ % rota.length];
                    Dose d = dose(p, "Paracetamol", "500 mg", "Oral",
                            now.toLocalDate().minusDays(day).atTime(hours[s], 15 * i), null, null);
                    if (i % 2 == 0) d.setStatus(DoseStatus.MISSED);
                    else d.markSkipped(simran, d.getScheduledAt().plusMinutes(20), "Patient refused", null);
                }
            }
        }

        // ---------- alerts from the latest scores ----------
        for (Patient p : List.of(ramesh, baljit, irfan, meena)) {
            vitals.findFirstByPatientOrderByRecordedAtDesc(p).ifPresent(v -> alerts.checkScore(p, v));
        }
        Alert old = alerts.raise(kavita, AlertType.HIGH_SCORE, Severity.WARNING, "SpO2 93% on air. Urgent review by nurse and doctor.",
                "SEED-1", anjali.getFullName());
        old.resolve(mehta.getFullName(), "Oxygen started at 2 L/min, SpO2 back to 96%", now.minusHours(4));

        // ---------- handoffs ----------
        // earlier shift: handed over and acknowledged (one of them late)
        LocalDateTime prevStart = clock.shiftStart().minusHours(clock.shift() == Shift.MORNING ? 12 : 6);
        Shift prev = Shift.at(prevStart);
        pastHandoff(sunita, simran, anjali, prev, prevStart, 8, 11);
        pastHandoff(irfan, simran, anjali, prev, prevStart, 8, 41);
        pastHandoff(harpreet, rohit, neha, prev, prevStart, 5, 9);
        pastHandoff(rajesh, rohit, neha, prev, prevStart, 5, 12);
        pastHandoff(gurpreet, rohit, neha, prev, prevStart, 4, 14);

        // this shift: Anjali has already sent four patients to Priya; two are still drafts
        handoffService.prepare(anjali);
        for (Patient p : List.of(irfan, kavita, meena, sunita)) {
            Handoff h = handoffs.findByPatientAndShiftAndShiftDateAndFromNurse(p, clock.shift(), clock.shiftStart().toLocalDate(), anjali).orElseThrow();
            h.setToNurse(priya);
            h.setStatus(HandoffStatus.SUBMITTED);
            h.setSubmittedAt(now.minusMinutes(12));
            handoffService.sealSeeded(h, anjali);
        }

        audit.log(kuldeep.getFullName(), "ASSIGN", "Ward 3B", "Morning assignments: Anjali Verma 6, Neha Joshi 5");
        audit.log(anjali.getFullName(), "RECORD_VITALS", "Bed 7", "NEWS2 7 (HIGH)");
        audit.log(mehta.getFullName(), "RESOLVE_ALERT", "Bed 4", "Oxygen started at 2 L/min");
        audit.log(anjali.getFullName(), "SUBMIT_HANDOFF", "Beds 1, 3, 4, 10", "To Priya Sharma");
    }

    private AppUser user(String name, String email, String pw, Role role, String title, String phone) {
        return users.save(new AppUser(name, email, pw, role, title, phone));
    }

    private Patient patient(String uhid, String name, int age, String g, int bed, String dx, String allergy,
                            int daysAgo, String doctor, AppUser nurse) {
        return patients.save(new Patient(uhid, name, age, g, bed, dx, allergy, clock.now().toLocalDate().minusDays(daysAgo), doctor, nurse));
    }

    private void vitalsTrend(Patient p, AppUser nurse, LocalDateTime now, int minutesAgo, Vitals... readings) {
        for (int i = 0; i < readings.length; i++) {
            int back = readings.length - 1 - i;
            vitals.save(new VitalSign(p, nurse, readings[i], now.minusMinutes(minutesAgo).minusHours(4L * back)));
        }
    }

    /** Two calm readings, then the latest one. */
    private void simple(Patient p, AppUser nurse, LocalDateTime now, int minutesAgo, Vitals latest) {
        Vitals calm = new Vitals(16, 97, false, 122, 80, 'A', 37.0);
        Vitals mid = new Vitals((16 + latest.respRate()) / 2, Math.max(latest.spo2(), 95), false,
                (122 + latest.systolicBp()) / 2, (80 + latest.pulse()) / 2, 'A', Math.round((37.0 + latest.temperature()) * 5) / 10.0);
        vitalsTrend(p, nurse, now, minutesAgo, calm, mid, latest);
    }

    private Dose dose(Patient p, String drug, String strength, String route, LocalDateTime at, DoseStatus status, AppUser by) {
        Dose d = new Dose(p, drug, strength, route, "Dr. S. Mehta", at);
        if (status == DoseStatus.GIVEN) d.markGiven(by, at.plusMinutes(6));
        return doses.save(d);
    }

    private void pastHandoff(Patient p, AppUser from, AppUser to, Shift shift, LocalDateTime start, int submitBeforeEnd, int ackAfter) {
        LocalDateTime end = Shift.endOf(start);
        Handoff h = new Handoff(p, from, shift, start.toLocalDate());
        handoffService.fill(h);
        h.setToNurse(to);
        h.setStatus(HandoffStatus.ACKNOWLEDGED);
        h.setSubmittedAt(end.minusMinutes(submitBeforeEnd));
        h.setAcknowledgedAt(end.plusMinutes(ackAfter));
        handoffs.save(h);
    }
}
