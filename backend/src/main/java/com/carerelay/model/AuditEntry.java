package com.carerelay.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "audit_log")
public class AuditEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 80)
    private String userName;

    @Column(length = 40)
    private String action;

    @Column(name = "record_ref", length = 60)
    private String record;

    @Column(length = 300)
    private String details;

    private LocalDateTime createdAt;

    protected AuditEntry() { }

    public AuditEntry(String userName, String action, String record, String details, LocalDateTime createdAt) {
        this.userName = userName;
        this.action = action;
        this.record = record;
        this.details = details;
        this.createdAt = createdAt;
    }

    public Long getId() { return id; }
    public String getUserName() { return userName; }
    public String getAction() { return action; }
    public String getRecord() { return record; }
    public String getDetails() { return details; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
