package com.carerelay.service;

import com.carerelay.model.AuditEntry;
import com.carerelay.repository.AuditRepository;
import org.springframework.stereotype.Service;

import java.time.temporal.ChronoUnit;
import java.util.List;

/** Keeps a record of who did what and when. Every entry is also chained into CareChain. */
@Service
public class AuditService {

    private final AuditRepository repo;
    private final WardClock clock;
    private final LedgerService ledger;

    public AuditService(AuditRepository repo, WardClock clock, LedgerService ledger) {
        this.repo = repo;
        this.clock = clock;
        this.ledger = ledger;
    }

    public void log(String user, String action, String record, String details) {
        // whole seconds, so the time reads back exactly the same from H2 and MySQL and the hash still matches
        AuditEntry e = repo.saveAndFlush(new AuditEntry(user, action, record, details, clock.now().truncatedTo(ChronoUnit.SECONDS)));
        ledger.recordAudit(e);
    }

    public List<AuditEntry> latest() {
        return repo.findTop60ByOrderByCreatedAtDesc();
    }
}
