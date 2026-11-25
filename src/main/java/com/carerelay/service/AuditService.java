package com.carerelay.service;

import com.carerelay.model.AuditEntry;
import com.carerelay.repository.AuditRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/** Keeps a record of who did what and when. */
@Service
public class AuditService {

    private final AuditRepository repo;
    private final WardClock clock;

    public AuditService(AuditRepository repo, WardClock clock) {
        this.repo = repo;
        this.clock = clock;
    }

    public void log(String user, String action, String record, String details) {
        repo.save(new AuditEntry(user, action, record, details, clock.now()));
    }

    public List<AuditEntry> latest() {
        return repo.findTop60ByOrderByCreatedAtDesc();
    }
}
