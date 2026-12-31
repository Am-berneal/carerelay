package com.carerelay.service;

import com.carerelay.core.HashChain;
import com.carerelay.model.AppUser;
import com.carerelay.model.AuditEntry;
import com.carerelay.model.Handoff;
import com.carerelay.model.LedgerBlock;
import com.carerelay.repository.AuditRepository;
import com.carerelay.repository.LedgerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Writes and checks CareChain, the hash-chained record of the ward.
 *
 * Two jobs:
 *  1. Every audit log entry gets a block, so a changed or deleted audit row is caught.
 *  2. Every handoff is sealed when it is submitted and sealed again when the next nurse accepts it,
 *     so anyone can see whether the handoff text was changed after it was handed over.
 */
@Service
public class LedgerService {

    public static final String SEALED = "HANDOFF_SEALED";
    public static final String RECEIVED = "HANDOFF_RECEIVED";

    /** Seal state of one handoff, shown on the incoming page. */
    public record SealCheck(String state, Long block, String shortHash) {
        public boolean isUnchanged() { return "UNCHANGED".equals(state); }
        public boolean isChanged() { return "CHANGED".equals(state); }
        public boolean isUnsealed() { return "NOT_SEALED".equals(state); }
    }

    private final LedgerRepository blocks;
    private final AuditRepository audits;
    private final WardClock clock;

    public LedgerService(LedgerRepository blocks, AuditRepository audits, WardClock clock) {
        this.blocks = blocks;
        this.audits = audits;
        this.clock = clock;
    }

    /** Adds one block on top of the chain. One at a time, so two blocks never get the same number. */
    @Transactional
    public synchronized LedgerBlock append(String actor, String action, String record, String payloadHash, Long auditId) {
        HashChain.Block prev = blocks.findTopByOrderByIndexNoDesc().map(LedgerBlock::toBlock).orElse(null);
        HashChain.Block next = HashChain.next(prev, clock.now().toString(), actor, action, record, payloadHash);
        return blocks.saveAndFlush(new LedgerBlock(next, auditId));
    }

    /** Block for an audit row: its hash covers every column of the row. */
    public void recordAudit(AuditEntry e) {
        append(e.getUserName(), e.getAction(), e.getRecord(), auditFingerprint(e), e.getId());
    }

    public static String auditFingerprint(AuditEntry e) {
        return HashChain.fingerprint(e.getUserName(), e.getAction(), e.getRecord(), e.getDetails(), e.getCreatedAt());
    }

    /** Hash of everything the next nurse reads in a handoff. */
    public static String handoffFingerprint(Handoff h) {
        return HashChain.fingerprint(
                h.getPatient().getId(), h.getShift(), h.getShiftDate(),
                h.getFromNurse() == null ? null : h.getFromNurse().getId(),
                h.getToNurse() == null ? null : h.getToNurse().getId(),
                h.getSituation(), h.getBackground(), h.getAssessment(), h.getRecommendation(),
                h.getSummary(), h.getPendingTasks(), h.isCritical(), h.getCriticalNote());
    }

    /** Seals the handoff as it is now. Used on submit (outgoing nurse) and on acknowledge (incoming nurse). */
    public LedgerBlock seal(Handoff h, AppUser by, String action) {
        return append(by.getFullName(), action, handoffRef(h), handoffFingerprint(h), null);
    }

    public SealCheck check(Handoff h) {
        Optional<LedgerBlock> last = blocks.findTopByRecordRefOrderByIndexNoDesc(handoffRef(h));
        if (last.isEmpty()) return new SealCheck("NOT_SEALED", null, null);
        LedgerBlock b = last.get();
        String state = b.getPayloadHash().equals(handoffFingerprint(h)) ? "UNCHANGED" : "CHANGED";
        return new SealCheck(state, b.getIndexNo(), b.getShortHash());
    }

    /**
     * Checks the whole chain, then checks that every audit row still matches the block that protects it.
     */
    @Transactional(readOnly = true)
    public HashChain.Check verify() {
        List<LedgerBlock> all = blocks.findAllByOrderByIndexNoAsc();
        HashChain.Check chain = HashChain.verify(all.stream().map(LedgerBlock::toBlock).toList());
        if (!chain.intact()) return chain;
        for (LedgerBlock b : all) {
            if (b.getAuditId() == null) continue;
            Optional<AuditEntry> row = audits.findById(b.getAuditId());
            if (row.isEmpty())
                return HashChain.Check.broken(all.size(), b.getIndexNo(),
                        "Audit entry #" + b.getAuditId() + " (block #" + b.getIndexNo() + ") was deleted.");
            if (!auditFingerprint(row.get()).equals(b.getPayloadHash()))
                return HashChain.Check.broken(all.size(), b.getIndexNo(),
                        "Audit entry #" + b.getAuditId() + " (block #" + b.getIndexNo() + ") was edited after it was written.");
        }
        return chain;
    }

    public List<LedgerBlock> latest() {
        return blocks.findTop60ByOrderByIndexNoDesc();
    }

    public Optional<LedgerBlock> head() {
        return blocks.findTopByOrderByIndexNoDesc();
    }

    public long size() {
        return blocks.count();
    }

    private static String handoffRef(Handoff h) {
        return "Handoff #" + h.getId();
    }
}
