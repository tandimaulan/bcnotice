package com.kyi.bc.notice.utils;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JdbcResultMapperTest {
    @Test
    void convertsDatabaseKeysRecursivelyToCamelCase() {
        Map<String, Object> result = JdbcResultMapper.toCamelCase(Map.of(
                "NOMOR_AJU", "001",
                "barang", List.of(Map.of("SERI_BARANG", 1))));

        assertEquals("001", result.get("nomorAju"));
        Map<?, ?> barang = (Map<?, ?>) ((List<?>) result.get("barang")).getFirst();
        assertEquals(1, barang.get("seriBarang"));
    }
}
