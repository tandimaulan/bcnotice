package com.kyi.bc.notice.repository;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class BcPersistenceTest {

    @Test
    void toColumnConvertsCamelCaseToSnakeCaseUpper() {
        assertEquals("KODE_BARANG", BcPersistence.toColumn("kodeBarang"));
        assertEquals("NOMOR_AJU", BcPersistence.toColumn("nomorAju"));
        assertEquals("ID", BcPersistence.toColumn("ID"));
        assertEquals("KODE_VALUTA", BcPersistence.toColumn("kodeValuta"));
    }

    @Test
    void toColumnHandlesAlreadyUpperCase() {
        assertEquals("KODE_BARANG", BcPersistence.toColumn("KODE_BARANG"));
        assertEquals("KODE_ASAL_BAHAN_BAKU", BcPersistence.toColumn("KODE_ASAL_BAHAN_BAKU"));
    }

    @Test
    void toColumnHandlesEmptyAndNull() {
        assertNull(BcPersistence.toColumn(null));
        assertEquals("", BcPersistence.toColumn(""));
    }

    @Test
    void toColumnHandlesAcronyms() {
        assertEquals("NOMOR_BC11", BcPersistence.toColumn("nomorBC11"));
        assertEquals("KODE_BC", BcPersistence.toColumn("kodeBC"));
        assertEquals("TANGGAL_BC11", BcPersistence.toColumn("tanggalBc11"));
    }

    @Test
    void asListReturnsEmptyListForNull() {
        assertTrue(BcPersistence.asList(null).isEmpty());
    }

    @Test
    void asListReturnsEmptyListForNonListValue() {
        assertTrue(BcPersistence.asList("string").isEmpty());
        assertTrue(BcPersistence.asList(42).isEmpty());
    }

    @Test
    void asListConvertsListOfMaps() {
        List<Map<String, Object>> source = Arrays.asList(
                Map.of("a", 1), Map.of("b", 2), Map.of("c", 3));
        List<Map<String, Object>> result = BcPersistence.asList(source);
        assertEquals(3, result.size());
        assertEquals(1, result.get(0).get("a"));
        assertEquals(2, result.get(1).get("b"));
    }

    @Test
    void asListFiltersNonMapElements() {
        List<Object> source = Arrays.asList(Map.of("a", 1), "not a map", 42);
        List<Map<String, Object>> result = BcPersistence.asList(source);
        assertEquals(1, result.size());
    }

    @Test
    void asListHandlesEmptyList() {
        assertTrue(BcPersistence.asList(List.of()).isEmpty());
    }
}
