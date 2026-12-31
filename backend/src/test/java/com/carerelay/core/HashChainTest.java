package com.carerelay.core;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** CareChain: the chain must stay intact when nothing changes, and point at the first block that was tampered with. */
class HashChainTest {

    private static List<HashChain.Block> chainOf(int n) {
        List<HashChain.Block> chain = new ArrayList<>();
        HashChain.Block prev = null;
        for (int i = 1; i <= n; i++) {
            prev = HashChain.next(prev, "2026-12-31T08:0" + i + ":00", "Anjali Verma", "GIVE_DOSE", "Bed " + i,
                    HashChain.fingerprint("Paracetamol", "500 mg", i));
            chain.add(prev);
        }
        return chain;
    }

    @Test
    void firstBlockStartsFromGenesisAndBlocksLink() {
        List<HashChain.Block> chain = chainOf(3);
        assertEquals(HashChain.GENESIS, chain.get(0).prevHash());
        assertEquals(chain.get(0).hash(), chain.get(1).prevHash());
        assertEquals(64, chain.get(2).hash().length());
    }

    @Test
    void untouchedChainIsIntact() {
        HashChain.Check c = HashChain.verify(chainOf(5));
        assertTrue(c.intact());
        assertEquals(5, c.checked());
        assertTrue(HashChain.verify(List.of()).intact());
    }

    @Test
    void editedBlockIsCaught() {
        List<HashChain.Block> chain = chainOf(5);
        HashChain.Block b = chain.get(2);
        chain.set(2, new HashChain.Block(b.index(), b.stampedAt(), "Someone else", b.action(), b.record(),
                b.payloadHash(), b.prevHash(), b.hash()));
        HashChain.Check c = HashChain.verify(chain);
        assertFalse(c.intact());
        assertEquals(3L, c.brokenAt());
    }

    @Test
    void rehashedBlockBreaksTheNextLink() {
        List<HashChain.Block> chain = chainOf(5);
        HashChain.Block b = chain.get(1);
        String newHash = HashChain.hashOf(b.index(), b.stampedAt(), b.actor(), "SKIP_DOSE", b.record(), b.payloadHash(), b.prevHash());
        chain.set(1, new HashChain.Block(b.index(), b.stampedAt(), b.actor(), "SKIP_DOSE", b.record(), b.payloadHash(), b.prevHash(), newHash));
        HashChain.Check c = HashChain.verify(chain);
        assertFalse(c.intact());
        assertEquals(3L, c.brokenAt());   // block 2 now looks fine on its own, but block 3 no longer links to it
    }

    @Test
    void deletedBlockIsCaught() {
        List<HashChain.Block> chain = chainOf(5);
        chain.remove(3);
        HashChain.Check c = HashChain.verify(chain);
        assertFalse(c.intact());
        assertEquals(4L, c.brokenAt());
    }

    @Test
    void fingerprintKeepsFieldsApart() {
        assertNotEquals(HashChain.fingerprint("ab", "c"), HashChain.fingerprint("a", "bc"));
        assertNotEquals(HashChain.fingerprint((Object) null), HashChain.fingerprint(""));
        assertEquals(HashChain.fingerprint("SpO2 94", 7), HashChain.fingerprint("SpO2 94", 7));
    }
}
