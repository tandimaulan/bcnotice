package com.kyi.bc.notice.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class BcTableTest {

    @Test
    void headerAndParentChildRelationsAreCorrect() {
        assertEquals("TB_BCHEAD", BcTable.DOKUMEN_HEADER.table());
        assertEquals("ID", BcTable.DOKUMEN_HEADER.idColumn());
        assertEquals("ID", BcTable.DOKUMEN_HEADER.pkColumn());
        assertNull(BcTable.DOKUMEN_HEADER.parentFkColumn());
        assertFalse(BcTable.DOKUMEN_HEADER.hasParentFk());
    }

    @Test
    void barangUsesBarangIdAsPrimaryKey() {
        assertEquals("TB_BCBARANG", BcTable.BARANG.table());
        assertEquals("ID_BARANG", BcTable.BARANG.idColumn());
        assertEquals("ID_BARANG", BcTable.BARANG.pkColumn());
        assertNull(BcTable.BARANG.parentFkColumn());
    }

    @Test
    void bahanBakuUsesIdBahanbakuAsPrimaryKey() {
        assertEquals("TB_BCBAHAN_BAKU", BcTable.BAHAN_BAKU.table());
        assertEquals("ID_BAHANBAKU", BcTable.BAHAN_BAKU.idColumn());
        assertEquals("ID_BAHANBAKU", BcTable.BAHAN_BAKU.pkColumn());
        assertNull(BcTable.BAHAN_BAKU.parentFkColumn());
    }

    @Test
    void barangChildrenReferenceBarangId() {
        assertEquals("ID_BARANG", BcTable.BARANG_TARIF.parentFkColumn());
        assertEquals("ID_BARANG_TARIF", BcTable.BARANG_TARIF.pkColumn());
        assertEquals("ID_BARANG", BcTable.BARANG_DOKUMEN.parentFkColumn());
        assertEquals("ID_BARANG", BcTable.BARANG_SPEK_KHUSUS.parentFkColumn());
        assertEquals("ID_BARANG", BcTable.BARANG_PEMILIK.parentFkColumn());
        assertTrue(BcTable.BARANG_TARIF.hasParentFk());
    }

    @Test
    void bahanBakuChildrenReferenceIdBahanbaku() {
        assertEquals("ID_BAHANBAKU", BcTable.BAHAN_BAKU_TARIF.parentFkColumn());
        assertEquals("ID_BAHAN_BAKU_TARIF", BcTable.BAHAN_BAKU_TARIF.pkColumn());
        assertEquals("ID_BAHANBAKU", BcTable.BAHAN_BAKU_DOKUMEN.parentFkColumn());
        assertEquals("ID_BAHAN_BAKU_DOKUMEN", BcTable.BAHAN_BAKU_DOKUMEN.pkColumn());
    }

    @Test
    void headerChildrenReferenceId() {
        assertEquals("ID", BcTable.ENTITAS.parentFkColumn());
        assertEquals("ID", BcTable.KEMASAN.parentFkColumn());
        assertEquals("ID", BcTable.KONTAINER.parentFkColumn());
        assertEquals("ID", BcTable.PENGANGKUT.parentFkColumn());
        assertEquals("ID", BcTable.PELENGKAP.parentFkColumn());
        assertEquals("ID", BcTable.PUNGUTAN.parentFkColumn());
        assertEquals("ID", BcTable.JAMINAN.parentFkColumn());
        assertEquals("ID", BcTable.BANK_DEVISA.parentFkColumn());
        assertEquals("ID", BcTable.KESIAPAN_BARANG.parentFkColumn());
    }

    @Test
    void pungutanUsesItsOwnSequenceBackedPrimaryKey() {
        assertEquals("ID_PUNGUTAN", BcTable.PUNGUTAN.idColumn());
        assertEquals("ID_PUNGUTAN", BcTable.PUNGUTAN.pkColumn());
        assertEquals("ID", BcTable.PUNGUTAN.parentFkColumn());
    }

    @Test
    void everyChildTableHasDistinctPrimaryAndParentKeys() {
        for (BcTable table : BcTable.values()) {
            if (table.hasParentFk()) {
                assertNotEquals(table.idColumn(), table.parentFkColumn(), table.name());
            }
        }
    }

    @Test
    void allTablesUseBcsysSchema() {
        for (BcTable t : BcTable.values()) {
            assertTrue(t.table().startsWith("TB_BC"), "Table " + t + " must start with TB_BC");
            assertTrue(t.sequence().startsWith("SEQ_TB_BC"), "Sequence " + t + " must start with SEQ_TB_BC");
        }
    }
}
