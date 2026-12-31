package com.carerelay.model;

import com.carerelay.core.HashChain;
import jakarta.persistence.*;

/** One block of CareChain, saved in the care_chain table. */
@Entity
@Table(name = "care_chain", indexes = @Index(name = "idx_chain_record", columnList = "record_ref"))
public class LedgerBlock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "index_no", nullable = false, unique = true)
    private long indexNo;

    @Column(name = "stamped_at", length = 40, nullable = false)
    private String stampedAt;

    @Column(length = 80)
    private String actor;

    @Column(length = 40)
    private String action;

    @Column(name = "record_ref", length = 60)
    private String recordRef;

    @Column(name = "payload_hash", length = 64, nullable = false)
    private String payloadHash;

    @Column(name = "prev_hash", length = 64, nullable = false)
    private String prevHash;

    @Column(length = 64, nullable = false, unique = true)
    private String hash;

    /** The audit_log row this block protects, if any. */
    @Column(name = "audit_id")
    private Long auditId;

    protected LedgerBlock() { }

    public LedgerBlock(HashChain.Block b, Long auditId) {
        this.indexNo = b.index();
        this.stampedAt = b.stampedAt();
        this.actor = b.actor();
        this.action = b.action();
        this.recordRef = b.record();
        this.payloadHash = b.payloadHash();
        this.prevHash = b.prevHash();
        this.hash = b.hash();
        this.auditId = auditId;
    }

    public HashChain.Block toBlock() {
        return new HashChain.Block(indexNo, stampedAt, actor, action, recordRef, payloadHash, prevHash, hash);
    }

    public Long getId() { return id; }
    public long getIndexNo() { return indexNo; }
    public String getStampedAt() { return stampedAt; }
    public String getActor() { return actor; }
    public String getAction() { return action; }
    public String getRecordRef() { return recordRef; }
    public String getPayloadHash() { return payloadHash; }
    public String getPrevHash() { return prevHash; }
    public String getHash() { return hash; }
    public Long getAuditId() { return auditId; }
    public String getShortHash() { return HashChain.shortHash(hash); }
    public String getShortPrev() { return HashChain.shortHash(prevHash); }
}
