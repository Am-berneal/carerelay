package com.carerelay.service;

import com.carerelay.core.HandoffRules;
import com.carerelay.core.News2Calculator;
import com.carerelay.core.SbarBuilder;
import com.carerelay.core.Shift;
import com.carerelay.model.*;
import com.carerelay.repository.DoseRepository;
import com.carerelay.repository.HandoffRepository;
import com.carerelay.repository.UserRepository;
import com.carerelay.repository.VitalSignRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class HandoffService {

    private static final DateTimeFormatter HM = DateTimeFormatter.ofPattern("HH:mm");

    private final HandoffRepository handoffs;
    private final VitalSignRepository vitals;
    private final DoseRepository doses;
    private final UserRepository users;
    private final PatientService patients;
    private final AiSummaryService ai;
    private final AlertService alerts;
    private final AuditService audit;
    private final LedgerService ledger;
    private final WardClock clock;
    private final boolean demoMode;

    public HandoffService(HandoffRepository handoffs, VitalSignRepository vitals, DoseRepository doses, UserRepository users,
                          PatientService patients, AiSummaryService ai, AlertService alerts, AuditService audit,
                          LedgerService ledger, WardClock clock, @Value("${app.demo-mode:false}") boolean demoMode) {
        this.handoffs = handoffs;
        this.vitals = vitals;
        this.doses = doses;
        this.users = users;
        this.patients = patients;
        this.ai = ai;
        this.alerts = alerts;
        this.audit = audit;
        this.ledger = ledger;
        this.clock = clock;
        this.demoMode = demoMode;
    }

    public boolean canStart() {
        return demoMode || HandoffRules.canStart(clock.shiftEnd(), clock.now());
    }

    public Handoff get(Long id) {
        return handoffs.findById(id).orElseThrow(() -> new NotFoundException("Handoff not found"));
    }

    /** The handoffs of every patient this nurse has, created and auto-filled the first time. */
    @Transactional
    public List<Handoff> prepare(AppUser nurse) {
        Shift shift = clock.shift();
        LocalDate date = clock.shiftStart().toLocalDate();
        List<Handoff> list = new ArrayList<>();
        for (Patient p : patients.assignedTo(nurse)) {
            Handoff h = handoffs.findByPatientAndShiftAndShiftDateAndFromNurse(p, shift, date, nurse).orElseGet(() -> {
                Handoff n = new Handoff(p, nurse, shift, date);
                fill(n);
                return handoffs.save(n);
            });
            list.add(h);
        }
        return list;
    }

    /** Writes the four SBAR parts and the pending tasks from what was recorded this shift. */
    public void fill(Handoff h) {
        Patient p = h.getPatient();
        List<VitalSign> history = vitals.findByPatientOrderByRecordedAtDesc(p);
        if (history.isEmpty()) {
            h.setSituation(p.getName() + ", Bed " + p.getBedNo() + ". No vitals recorded yet.");
            h.setBackground("Admitted with " + p.getDiagnosis() + ".");
            h.setAssessment("Vitals needed.");
            h.setRecommendation("Record a full set of vitals.");
            return;
        }
        VitalSign latest = history.get(0);
        int previous = history.size() > 1 ? history.get(1).getNews2Score() : latest.getNews2Score();
        List<String> missed = missedThisShift(p);
        List<String> pending = pendingTasks(p, latest);
        SbarBuilder.Sbar s = SbarBuilder.build(p.getName(), p.getAge(), p.getGender().charAt(0), String.valueOf(p.getBedNo()),
                p.getDiagnosis(), p.getAllergies(), previous, latest.toVitals(), missed, pending);
        h.setSituation(s.situation());
        h.setBackground(s.background());
        h.setAssessment(s.assessment());
        h.setRecommendation(s.recommendation());
        h.setPendingTasks(String.join("\n", pending));
        boolean critical = latest.getRisk() == News2Calculator.Risk.HIGH;
        h.setCritical(critical);
        h.setCriticalNote(critical ? "Critical: NEWS2 " + latest.getNews2Score() + ", doctor informed" : null);
    }

    private List<String> missedThisShift(Patient p) {
        List<String> out = new ArrayList<>();
        LocalDateTime now = clock.now();
        for (Dose d : doses.findByPatientAndScheduledAtBetweenOrderByScheduledAt(p, clock.shiftStart(), now)) {
            if (d.getStatus() == DoseStatus.SKIPPED)
                out.add(d.getDrug() + " " + d.getStrength() + " at " + d.getScheduledAt().format(HM) + " (" + d.getSkipReason().toLowerCase() + ")");
            else if (d.getStatus() == DoseStatus.DUE && d.getScheduledAt().plusMinutes(30).isBefore(now))
                out.add(d.getDrug() + " " + d.getStrength() + " at " + d.getScheduledAt().format(HM) + " (overdue)");
        }
        return out;
    }

    private List<String> pendingTasks(Patient p, VitalSign latest) {
        List<String> out = new ArrayList<>();
        LocalDateTime now = clock.now();
        if (latest.getRisk() == News2Calculator.Risk.HIGH || latest.getRisk() == News2Calculator.Risk.MEDIUM)
            out.add("Recheck vitals at " + now.plusMinutes(30).format(HM));
        for (Dose d : doses.findByPatientAndScheduledAtBetweenOrderByScheduledAt(p, now, clock.shiftEnd().plusHours(6))) {
            if (d.getStatus() == DoseStatus.DUE)
                out.add(d.getDrug() + " " + d.getStrength() + " " + d.getRoute() + " due " + d.getScheduledAt().format(HM));
            if (out.size() >= 4) break;
        }
        if (p.getNotes() != null && !p.getNotes().isBlank()) out.add(p.getNotes());
        return out;
    }

    @Transactional
    public void save(Long id, AppUser nurse, String s, String b, String a, String r, String pending) {
        Handoff h = ownEditable(id, nurse);
        h.setSituation(clean(s));
        h.setBackground(clean(b));
        h.setAssessment(clean(a));
        h.setRecommendation(clean(r));
        h.setPendingTasks(clean(pending));
    }

    @Transactional
    public void rebuild(Long id, AppUser nurse) {
        fill(ownEditable(id, nurse));
    }

    @Transactional
    public AiSummaryService.Summary summarise(Long id, AppUser nurse) {
        Handoff h = ownEditable(id, nurse);
        List<VitalSign> history = vitals.findByPatientOrderByRecordedAtDesc(h.getPatient());
        VitalSign latest = history.isEmpty() ? null : history.get(0);
        int previous = history.size() > 1 ? history.get(1).getNews2Score() : (latest == null ? 0 : latest.getNews2Score());
        AiSummaryService.Summary sum = ai.summarise(h, latest, previous, missedThisShift(h.getPatient()));
        h.setSummary(sum.text());
        h.setSummarySource(sum.source());
        return sum;
    }

    @Transactional
    public void submit(Long id, AppUser nurse, Long toNurseId) {
        if (!canStart())
            throw new CareException("The handoff opens 30 minutes before the shift ends.");
        Handoff h = ownEditable(id, nurse);
        if (toNurseId == null) throw new CareException("Choose the nurse of the next shift.");
        AppUser to = users.findById(toNurseId).orElseThrow(() -> new NotFoundException("Nurse not found"));
        if (to.getId().equals(nurse.getId())) throw new CareException("You cannot hand over to yourself.");
        if (blank(h.getSituation()) || blank(h.getAssessment()) || blank(h.getRecommendation()))
            throw new CareException("Situation, Assessment and Recommendation must not be empty.");
        h.setToNurse(to);
        h.setStatus(HandoffStatus.SUBMITTED);
        h.setSubmittedAt(clock.now());
        boolean late = HandoffRules.isLateSubmit(clock.shiftEnd(), clock.now());
        audit.log(nurse.getFullName(), "SUBMIT_HANDOFF", "Bed " + h.getPatient().getBedNo(),
                "To " + to.getFullName() + (late ? " (late)" : ""));
        ledger.seal(h, nurse, LedgerService.SEALED);   // CareChain: what was handed over, fixed from now on
    }

    /** CareChain seal state of each handoff, by handoff id. */
    public java.util.Map<Long, LedgerService.SealCheck> seals(List<Handoff> list) {
        java.util.Map<Long, LedgerService.SealCheck> map = new java.util.HashMap<>();
        for (Handoff h : list) map.put(h.getId(), ledger.check(h));
        return map;
    }

    /** Seals a handoff that was created as demo data. */
    public void sealSeeded(Handoff h, AppUser by) {
        ledger.seal(h, by, LedgerService.SEALED);
    }

    public List<Handoff> incoming(AppUser nurse) {
        return handoffs.findByToNurseAndSubmittedAtAfterOrderByPatientBedNo(nurse, clock.now().minusHours(14));
    }

    @Transactional
    public void acknowledge(Long id, AppUser nurse) {
        Handoff h = get(id);
        checkReceiver(h, nurse);
        if (h.getStatus() == HandoffStatus.ACKNOWLEDGED) throw new CareException("This patient is already acknowledged.");
        if (h.getStatus() == HandoffStatus.QUERIED) throw new CareException("Wait for the answer to your question first.");
        h.setStatus(HandoffStatus.ACKNOWLEDGED);
        h.setAcknowledgedAt(clock.now());
        h.getPatient().setAssignedNurse(nurse);   // the incoming nurse now looks after this patient
        audit.log(nurse.getFullName(), "ACKNOWLEDGE", "Bed " + h.getPatient().getBedNo(), "From " + h.getFromNurse().getFullName());
        ledger.seal(h, nurse, LedgerService.RECEIVED);  // CareChain: the incoming nurse signs for the same text
    }

    @Transactional
    public void ask(Long id, AppUser nurse, String question) {
        Handoff h = get(id);
        checkReceiver(h, nurse);
        if (blank(question)) throw new CareException("Type your question first.");
        h.setQuestion(question.strip());
        h.setAnswer(null);
        h.setStatus(HandoffStatus.QUERIED);
        audit.log(nurse.getFullName(), "ASK_QUESTION", "Bed " + h.getPatient().getBedNo(), question.strip());
    }

    @Transactional
    public void answer(Long id, AppUser nurse, String answer) {
        Handoff h = get(id);
        if (h.getFromNurse() == null || !h.getFromNurse().getId().equals(nurse.getId()))
            throw new CareException("Only the nurse who gave this handoff can answer.");
        if (blank(answer)) throw new CareException("Type your answer first.");
        h.setAnswer(answer.strip());
        h.setStatus(HandoffStatus.SUBMITTED);
        audit.log(nurse.getFullName(), "ANSWER_QUESTION", "Bed " + h.getPatient().getBedNo(), answer.strip());
    }

    /** Runs every minute: alerts the head nurse when a handoff is not acknowledged 30 min after shift start. */
    @Transactional
    public void escalateLate() {
        for (Handoff h : handoffs.findByStatus(HandoffStatus.SUBMITTED)) {
            LocalDateTime nextStart = Shift.endOf(LocalDateTime.of(h.getShiftDate(), h.getShift().getStart()));
            if (HandoffRules.needsEscalation(nextStart, h.getAcknowledgedAt(), clock.now())) {
                alerts.raise(h.getPatient(), AlertType.HANDOFF_NOT_ACKNOWLEDGED, Severity.WARNING,
                        "Handoff from " + h.getFromNurse().getFullName() + " to "
                                + (h.getToNurse() == null ? "next shift" : h.getToNurse().getFullName()) + " not acknowledged in 30 min.",
                        "HO-" + h.getId(), h.getToNurse() == null ? null : h.getToNurse().getFullName());
            }
        }
    }

    public List<Handoff> recent() {
        return handoffs.findBySubmittedAtAfterOrderBySubmittedAtDesc(clock.now().minusHours(24));
    }

    /** On time = submitted by shift end and acknowledged within 30 minutes of the next shift starting. */
    public boolean onTime(Handoff h) {
        if (h.getSubmittedAt() == null) return false;
        LocalDateTime end = Shift.endOf(LocalDateTime.of(h.getShiftDate(), h.getShift().getStart()));
        boolean submitted = !h.getSubmittedAt().isAfter(end);
        boolean acked = h.getAcknowledgedAt() != null && !h.getAcknowledgedAt().isAfter(end.plusMinutes(HandoffRules.ACK_DEADLINE_MIN));
        return submitted && (acked || (h.getAcknowledgedAt() == null && clock.now().isBefore(end.plusMinutes(HandoffRules.ACK_DEADLINE_MIN))));
    }

    private Handoff ownEditable(Long id, AppUser nurse) {
        Handoff h = get(id);
        if (h.getFromNurse() == null || !h.getFromNurse().getId().equals(nurse.getId()))
            throw new CareException("You can only edit your own handoffs.");
        if (!h.isEditable()) throw new CareException("This handoff is already submitted and can no longer be edited.");
        return h;
    }

    private void checkReceiver(Handoff h, AppUser nurse) {
        if (h.getToNurse() == null || !h.getToNurse().getId().equals(nurse.getId()))
            throw new CareException("This handoff was given to another nurse.");
    }

    private static boolean blank(String s) { return s == null || s.isBlank(); }
    private static String clean(String s) { return s == null ? null : s.strip(); }
}
