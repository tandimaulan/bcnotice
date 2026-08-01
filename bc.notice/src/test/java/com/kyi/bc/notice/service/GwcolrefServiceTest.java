package com.kyi.bc.notice.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GwcolrefServiceTest {
    private JdbcTemplate jdbc;
    private GwcolrefService service;

    @BeforeEach
    void setUp() {
        jdbc = mock(JdbcTemplate.class);
        service = new GwcolrefService(jdbc);
    }

    @Test
    void findFiltersByColumnReferenceGroupAndName() {
        List<Map<String, Object>> expected = List.of(
                Map.of("REF_NOB", "BC24", "REF_NO", "CT", "NM_NOS", "Carton"));
        when(jdbc.queryForList(anyString(), any(Object[].class))).thenReturn(expected);

        List<Map<String, Object>> result = service.find(
                "kode_jenis_kemasan", "bc24", "carton");

        assertEquals(expected, result);
        ArgumentCaptor<Object[]> params = ArgumentCaptor.forClass(Object[].class);
        verify(jdbc).queryForList(anyString(), params.capture());
        assertEquals(List.of("KODE_JENIS_KEMASAN", "BC24", "%CARTON%", "%CARTON%"),
                List.of(params.getValue()));
    }

    @Test
    void findCodesReturnsEveryReferenceColumnGroup() {
        List<Map<String, Object>> expected = List.of(
                Map.of("KODE", "KODE_NEGARA", "NAMA", "Negara", "JUMLAH_DATA", 250));
        when(jdbc.queryForList(anyString())).thenReturn(expected);

        assertEquals(expected, service.findCodes());
        verify(jdbc).queryForList(anyString());
    }

    @Test
    void findRejectsMissingColumn() {
        assertThrows(IllegalArgumentException.class, () -> service.find(" ", null, null));
    }
}
