package com.carerelay.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/** One scheduled dose of a medicine for a patient. */
@Entity
@Table(name = "doses", indexes = @Index(name = "idx_doses_time", columnList = "scheduled_at"))
public class Dose {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Patient patient;

    @Column(nullable = false, length = 60)
    private String drug;

    @Column(length = 30)
    private String strength;

    @Column(length = 20)
    private String route;

    @Column(length = 60)
    private String orderedBy;

    @Column(name = "scheduled_at")
    private LocalDateTime scheduledAt;

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private DoseStatus status = DoseStatus.DUE;

    @ManyToOne(fetch = FetchType.LAZY)
    private AppUser givenBy;

    private LocalDateTime givenAt;

    @Column(length = 60)
    private String skipReason;

    @Column(length = 200)
    private String note;

    protected Dose() { }

    public Dose(Patient patient, String drug, String strength, String route, String orderedBy, LocalDateTime scheduledAt) {
        this.patient = patient;
        this.drug = drug;
        this.strength = strength;
        this.route = route;
        this.orderedBy = orderedBy;
        this.scheduledAt = scheduledAt;
    }

    public void markGiven(AppUser nurse, LocalDateTime at) {
        this.status = DoseStatus.GIVEN;
        this.givenBy = nurse;
        this.givenAt = at;
    }

    public void markSkipped(AppUser nurse, LocalDateTime at, String reason, String note) {
        this.status = DoseStatus.SKIPPED;
        this.givenBy = nurse;
        this.givenAt = at;
        this.skipReason = reason;
        this.note = note;
    }

    public Long getId() { return id; }
    public Patient getPatient() { return patient; }
    public String getDrug() { return drug; }
    public String getStrength() { return strength; }
    public String getRoute() { return route; }
    public String getOrderedBy() { return orderedBy; }
    public LocalDateTime getScheduledAt() { return scheduledAt; }
    public DoseStatus getStatus() { return status; }
    public void setStatus(DoseStatus status) { this.status = status; }
    public AppUser getGivenBy() { return givenBy; }
    public LocalDateTime getGivenAt() { return givenAt; }
    public String getSkipReason() { return skipReason; }
    public String getNote() { return note; }
}
