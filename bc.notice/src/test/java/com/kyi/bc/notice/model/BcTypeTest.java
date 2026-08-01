package com.kyi.bc.notice.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BcTypeTest {

    @Test
    void allExpectedBcTypesAreSupported() {
        BcType[] types = BcType.values();
        assertEquals(9, types.length);
        assertEquals("23", BcType.BC23.kode());
        assertEquals("25", BcType.BC25.kode());
        assertEquals("30", BcType.BC30.kode());
        assertEquals("33", BcType.BC33.kode());
        assertEquals("27", BcType.BC27.kode());
        assertEquals("40", BcType.BC40.kode());
        assertEquals("41", BcType.BC41.kode());
        assertEquals("261", BcType.BC261.kode());
        assertEquals("262", BcType.BC262.kode());
    }

    @Test
    void fromKodeResolvesCorrectly() {
        assertEquals(BcType.BC23, BcType.fromKode("23"));
        assertEquals(BcType.BC30, BcType.fromKode("30"));
        assertEquals(BcType.BC33, BcType.fromKode("33"));
        assertEquals(BcType.BC261, BcType.fromKode("261"));
    }

    @Test
    void fromKodeThrowsForUnknown() {
        assertThrows(IllegalArgumentException.class, () -> BcType.fromKode("99"));
        assertThrows(IllegalArgumentException.class, () -> BcType.fromKode(""));
    }

    @Test
    void labelsAreHumanReadable() {
        for (BcType t : BcType.values()) {
            assertNotNull(t.label());
            assertTrue(t.label().startsWith("BC"), "Label " + t + " must start with BC");
        }
    }
}
