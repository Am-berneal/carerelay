package com.carerelay.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "alerts")
public class Alert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private Patient patient;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private AlertType type;

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private Severity severity;

    @Column(length = 250)
    private String message;

    /** Stops the same alert being raised twice, for example "DOSE-42". */
    @Column(length = 40)
    private String refKey;

    @Column(length = 80)
    private String owner;

    private LocalDateTime raisedAt;

    @Column(length = 80)
    private String resolvedBy;

    private LocalDateTime resolvedAt;

    @Column(length = 200)
    private String resolution;

    protected Alert() { }

    public Alert(Patient patient, AlertType type, Severity severity, String message, String refKey, String owner, LocalDateTime raisedAt) {
        this.patient = patient;
        this.type = type;
        this.severity = severity;
        this.message = message;
        this.refKey = refKey;
        this.owner = owner;
        this.raisedAt = raisedAt;
    }

    public boolean isOpen() { return resolvedAt == null; }

    public void resolve(String by, String resolution, LocalDateTime at) {
        this.resolvedBy = by;
        this.resolution = resolution;
        this.resolvedAt = at;
    }

    public Long getId() { return id; }
    public Patient getPatient() { return patient; }
    public AlertType getType() { return type; }
    public Severity getSeverity() { return severity; }
    public String getMessage() { return message; }
    public String getRefKey() { return refKey; }
    public String getOwner() { return owner; }
    public LocalDateTime getRaisedAt() { return raisedAt; }
    public String getResolvedBy() { return resolvedBy; }
    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public String getResolution() { return resolution; }
}
