package com.carerelay.model;

import com.carerelay.core.Shift;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/** The SBAR handoff of one patient from one shift to the next. */
@Entity
@Table(name = "handoffs")
public class Handoff {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY)
    private AppUser fromNurse;

    @ManyToOne(fetch = FetchType.LAZY)
    private AppUser toNurse;

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private Shift shift;

    private LocalDate shiftDate;

    @Column(length = 1000) private String situation;
    @Column(length = 1000) private String background;
    @Column(length = 1000) private String assessment;
    @Column(length = 1000) private String recommendation;
    @Column(length = 1000) private String summary;
    @Column(length = 20) private String summarySource;
    /** One task per line. */
    @Column(length = 1000) private String pendingTasks;

    private boolean critical;
    @Column(length = 200) private String criticalNote;

    @Enumerated(EnumType.STRING)
    @Column(length = 15)
    private HandoffStatus status = HandoffStatus.DRAFT;

    @Column(length = 500) private String question;
    @Column(length = 500) private String answer;

    private LocalDateTime submittedAt;
    private LocalDateTime acknowledgedAt;

    protected Handoff() { }

    public Handoff(Patient patient, AppUser fromNurse, Shift shift, LocalDate shiftDate) {
        this.patient = patient;
        this.fromNurse = fromNurse;
        this.shift = shift;
        this.shiftDate = shiftDate;
    }

    public List<String> getPendingList() {
        if (pendingTasks == null || pendingTasks.isBlank()) return List.of();
        return Arrays.stream(pendingTasks.split("\\R")).map(String::strip).filter(s -> !s.isEmpty()).toList();
    }

    public boolean isEditable() {
        return status == HandoffStatus.DRAFT || status == HandoffStatus.QUERIED;
    }

    public Long getId() { return id; }
    public Patient getPatient() { return patient; }
    public AppUser getFromNurse() { return fromNurse; }
    public AppUser getToNurse() { return toNurse; }
    public void setToNurse(AppUser toNurse) { this.toNurse = toNurse; }
    public Shift getShift() { return shift; }
    public LocalDate getShiftDate() { return shiftDate; }
    public String getSituation() { return situation; }
    public void setSituation(String situation) { this.situation = situation; }
    public String getBackground() { return background; }
    public void setBackground(String background) { this.background = background; }
    public String getAssessment() { return assessment; }
    public void setAssessment(String assessment) { this.assessment = assessment; }
    public String getRecommendation() { return recommendation; }
    public void setRecommendation(String recommendation) { this.recommendation = recommendation; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public String getSummarySource() { return summarySource; }
    public void setSummarySource(String summarySource) { this.summarySource = summarySource; }
    public String getPendingTasks() { return pendingTasks; }
    public void setPendingTasks(String pendingTasks) { this.pendingTasks = pendingTasks; }
    public boolean isCritical() { return critical; }
    public void setCritical(boolean critical) { this.critical = critical; }
    public String getCriticalNote() { return criticalNote; }
    public void setCriticalNote(String criticalNote) { this.criticalNote = criticalNote; }
    public HandoffStatus getStatus() { return status; }
    public void setStatus(HandoffStatus status) { this.status = status; }
    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }
    public String getAnswer() { return answer; }
    public void setAnswer(String answer) { this.answer = answer; }
    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }
    public LocalDateTime getAcknowledgedAt() { return acknowledgedAt; }
    public void setAcknowledgedAt(LocalDateTime acknowledgedAt) { this.acknowledgedAt = acknowledgedAt; }
}
