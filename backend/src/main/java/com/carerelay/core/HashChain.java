package com.carerelay.core;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;

/**
 * CareChain: the blockchain idea, kept small.
 *
 * Every important action becomes a block. Each block stores the SHA-256 hash of the block before it,
 * so the blocks form a chain. If anyone edits, deletes or reorders an old block (or the record it points to)
 * straight in the database, the hashes stop matching and {@link #verify} shows exactly where.
 *
 * There is no mining, no coins and no network here: one hospital server keeps the chain.
 * Plain Java, no Spring, so it can be tested on its own.
 */
public final class HashChain {

    /** The "previous hash" of the very first block. */
    public static final String GENESIS = "0".repeat(64);

    private HashChain() { }

    /** One link of the chain. {@code stampedAt} is kept as text so the hash can be worked out again exactly. */
    public record Block(long index, String stampedAt, String actor, String action, String record,
                        String payloadHash, String prevHash, String hash) { }

    /** Result of checking the whole chain. {@code brokenAt} is the first bad block, or null when all is well. */
    public record Check(boolean intact, long checked, Long brokenAt, String reason) {
        public static Check ok(long checked) { return new Check(true, checked, null, null); }
        public static Check broken(long checked, long at, String reason) { return new Check(false, checked, at, reason); }
    }

    public static String sha256(String text) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is not available", e);
        }
    }

    /**
     * Hash of several values together. Each value is written with its length first,
     * so "ab"+"c" and "a"+"bc" can never give the same hash. null and "" are different too.
     */
    public static String fingerprint(Object... parts) {
        StringBuilder sb = new StringBuilder();
        for (Object part : parts) {
            if (part == null) { sb.append("-1:;"); continue; }
            String s = String.valueOf(part);
            sb.append(s.length()).append(':').append(s).append(';');
        }
        return sha256(sb.toString());
    }

    public static String hashOf(long index, String stampedAt, String actor, String action, String record,
                                String payloadHash, String prevHash) {
        return fingerprint(index, stampedAt, actor, action, record, payloadHash, prevHash);
    }

    /** Builds the block that comes after {@code prev} (null for the first block). */
    public static Block next(Block prev, String stampedAt, String actor, String action, String record, String payloadHash) {
        long index = prev == null ? 1 : prev.index() + 1;
        String prevHash = prev == null ? GENESIS : prev.hash();
        String hash = hashOf(index, stampedAt, actor, action, record, payloadHash, prevHash);
        return new Block(index, stampedAt, actor, action, record, payloadHash, prevHash, hash);
    }

    /** Walks the chain from the first block and stops at the first problem. The list must be in index order. */
    public static Check verify(List<Block> chain) {
        String expectedPrev = GENESIS;
        long expectedIndex = 1;
        for (Block b : chain) {
            if (b.index() != expectedIndex)
                return Check.broken(expectedIndex - 1, expectedIndex, "Block #" + expectedIndex + " is missing or out of order.");
            if (!expectedPrev.equals(b.prevHash()))
                return Check.broken(expectedIndex - 1, b.index(), "Block #" + b.index() + " no longer links to the block before it.");
            String recomputed = hashOf(b.index(), b.stampedAt(), b.actor(), b.action(), b.record(), b.payloadHash(), b.prevHash());
            if (!recomputed.equals(b.hash()))
                return Check.broken(expectedIndex - 1, b.index(), "Block #" + b.index() + " was changed after it was written.");
            expectedPrev = b.hash();
            expectedIndex++;
        }
        return Check.ok(chain.size());
    }

    /** First 10 characters of a hash, for showing on screen. */
    public static String shortHash(String hash) {
        return hash == null ? "" : hash.substring(0, Math.min(10, hash.length()));
    }
}
