package com.kyi.bc.notice.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Compile-time smoke test that ensures model setters/getters behave as expected. */
class BcNoticeEntityTest {

    @Test
    void barangEntityStoresHeaderForeignKey() {
        BarangEntity barang = new BarangEntity();
        barang.setIdBarang(123L);
        barang.setId(7L);
        barang.setKodeBarang("KB-1");
        barang.setUraian("Test barang");
        assertEquals(123L, barang.getIdBarang());
        assertEquals(7L, barang.getId());
        assertEquals("KB-1", barang.getKodeBarang());
        assertNotNull(barang.toString());
        assertTrue(barang.toString().contains("KB-1"));
    }

    @Test
    void bahanBakuTarifEntityPropagatesAllFields() {
        BahanBakuTarifEntity tarif = new BahanBakuTarifEntity();
        tarif.setIdBahanBaku(11L);
        tarif.setIdBarang(22L);
        tarif.setKodeFasilitasTarif("F1");
        tarif.setNilaiBayar(new java.math.BigDecimal("1234.56"));
        assertEquals(11L, tarif.getIdBahanBaku());
        assertEquals(22L, tarif.getIdBarang());
        assertEquals("F1", tarif.getKodeFasilitasTarif());
        assertEquals(0, new java.math.BigDecimal("1234.56").compareTo(tarif.getNilaiBayar()));
    }
}
