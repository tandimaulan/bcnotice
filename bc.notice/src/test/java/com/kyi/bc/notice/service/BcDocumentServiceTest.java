package com.kyi.bc.notice.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.startsWith;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.mockito.Mockito.mock;

import com.kyi.bc.notice.config.CeisaProperties;
import com.kyi.bc.notice.model.BcTable;
import com.kyi.bc.notice.model.BcType;
import com.kyi.bc.notice.repository.BcPersistence;

class BcDocumentServiceTest {

    private BcPersistence persistence = mock(BcPersistence.class);
    private JdbcTemplate jdbc = mock(JdbcTemplate.class);
    private CeisaClient ceisaClient = mock(CeisaClient.class);
    private CeisaProperties ceisaProperties = mock(CeisaProperties.class);
    private CeisaSchemaValidationService schemaValidationService = mock(CeisaSchemaValidationService.class);
    private BcDocumentService service = new BcDocumentService(persistence, jdbc, ceisaClient, ceisaProperties, schemaValidationService);


    @Test
    void submitInsertsHeaderAndChildrenThenReturnsCombinedResponse() {
        when(persistence.insertRow(eq(BcTable.DOKUMEN_HEADER), any()))
                .thenReturn(1L);
        when(persistence.insertChildren(eq(BcTable.ENTITAS), eq(1L), any()))
                .thenReturn(List.of(10L, 11L));

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("nomorAju", "0001");
        payload.put("kodeDokumen", "30");
        payload.put("entitas", List.of(Map.of("nama", "A"), Map.of("nama", "B")));

        Map<String, Object> result = service.submit(BcType.BC30, payload, false, false);

        assertEquals(1L, result.get("id"));
        assertEquals("0001", result.get("nomorAju"));
        assertEquals("30", result.get("kodeDokumen"));
        assertTrue((Boolean) result.get("localStored"));
        assertFalse(result.containsKey("forwarded"));
        verify(persistence).insertRow(eq(BcTable.DOKUMEN_HEADER), any());
    }

    @Test
    void submitForwardsToCeisaWhenEnabled() {
        when(ceisaProperties.isForwardToCeisa()).thenReturn(true);
        when(persistence.insertRow(eq(BcTable.DOKUMEN_HEADER), any())).thenReturn(99L);
        when(ceisaClient.kirimDokumen(anyMap(), eq(false), eq(false)))
                .thenReturn(Map.of("idHeader", "abc-123", "status", "OK", "message", "Sukses"));

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("nomorAju", "X");
        Map<String, Object> result = service.submit(BcType.BC30, payload, false, false);

        assertTrue((Boolean) result.get("forwarded"));
        assertEquals("abc-123", result.get("ceisaIdHeader"));
        assertEquals("OK", result.get("ceisaStatus"));
    }

    @Test
    void submitCapturesCeisaFailureWithoutThrowing() {
        when(ceisaProperties.isForwardToCeisa()).thenReturn(true);
        when(persistence.insertRow(eq(BcTable.DOKUMEN_HEADER), any())).thenReturn(7L);
        when(ceisaClient.kirimDokumen(anyMap(), anyBoolean(), anyBoolean()))
                .thenThrow(new RuntimeException("network error"));

        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("nomorAju", "X");
        Map<String, Object> result = service.submit(BcType.BC30, payload, false, false);

        assertEquals(7L, result.get("id"));
        assertFalse((Boolean) result.get("forwarded"));
        assertEquals("network error", result.get("forwardError"));
    }

    @Test
    void barangInsertSetsIdColumnForLogicalLink() {
        when(persistence.insertRow(eq(BcTable.DOKUMEN_HEADER), any())).thenReturn(5L);
        when(persistence.insertRow(eq(BcTable.BARANG), any())).thenReturn(101L);

        Map<String, Object> barangItem = new LinkedHashMap<>();
        barangItem.put("kodeBarang", "BRG001");
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("barang", List.of(barangItem));

        service.submit(BcType.BC23, payload, false, false);

        ArgumentCaptor<Map<String, Object>> captor = ArgumentCaptor.forClass(Map.class);
        verify(persistence).insertRow(eq(BcTable.BARANG), captor.capture());
        assertEquals(5L, captor.getValue().get("ID"));
    }

    @Test
    void bahanBakuInsertSetsBarangIdAndIdColumns() {
        when(persistence.insertRow(eq(BcTable.DOKUMEN_HEADER), any())).thenReturn(5L);
        when(persistence.insertRow(eq(BcTable.BARANG), any())).thenReturn(101L);
        when(persistence.insertRow(eq(BcTable.BAHAN_BAKU), any())).thenReturn(201L);

        Map<String, Object> bb = new LinkedHashMap<>();
        bb.put("kodeBarang", "RAW001");
        Map<String, Object> barangItem = new LinkedHashMap<>();
        barangItem.put("bahanBaku", List.of(bb));
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("barang", List.of(barangItem));

        service.submit(BcType.BC25, payload, false, false);

        ArgumentCaptor<Map<String, Object>> captor = ArgumentCaptor.forClass(Map.class);
        verify(persistence).insertRow(eq(BcTable.BAHAN_BAKU), captor.capture());
        Map<String, Object> captured = captor.getValue();
        assertEquals(101L, captured.get("ID_BARANG"));
        assertEquals(5L, captured.get("ID"));
    }

    @Test
    void bc30AlsoPersistsBarangSpekKhususAndPemilik() {
        when(persistence.insertRow(eq(BcTable.DOKUMEN_HEADER), any())).thenReturn(5L);
        when(persistence.insertRow(eq(BcTable.BARANG), any())).thenReturn(101L);

        Map<String, Object> barangItem = new LinkedHashMap<>();
        barangItem.put("barangSpekKhusus", List.of(Map.of("kodeSpekKhusus", 3001)));
        barangItem.put("barangPemilik", List.of(Map.of("seriEntitas", 1)));
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("barang", List.of(barangItem));

        service.submit(BcType.BC30, payload, false, false);

        verify(persistence).insertChildren(eq(BcTable.BARANG_SPEK_KHUSUS), eq(101L), any());
        verify(persistence).insertChildren(eq(BcTable.BARANG_PEMILIK), eq(101L), any());
    }

    @Test
    void bc23DoesNotInsertBc30OnlyChildren() {
        when(persistence.insertRow(eq(BcTable.DOKUMEN_HEADER), any())).thenReturn(5L);
        when(persistence.insertRow(eq(BcTable.BARANG), any())).thenReturn(101L);

        Map<String, Object> barangItem = new LinkedHashMap<>();
        barangItem.put("barangSpekKhusus", List.of(Map.of("kodeSpekKhusus", 3001)));
        barangItem.put("barangPemilik", List.of(Map.of("seriEntitas", 1)));
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("barang", List.of(barangItem));

        service.submit(BcType.BC23, payload, false, false);

        verify(persistence, never()).insertChildren(eq(BcTable.BARANG_SPEK_KHUSUS), anyLong(), any());
        verify(persistence, never()).insertChildren(eq(BcTable.BARANG_PEMILIK), anyLong(), any());
    }

    @Test
    void deleteCascadeExecutesAllDeleteStatements() {
        when(jdbc.update(anyString(), any(Object.class))).thenReturn(1);

        boolean result = service.deleteCascade(99L);
        assertTrue(result);

        verify(jdbc, atLeastOnce()).update(startsWith("DELETE FROM BCSYS.TB_BCBAHAN_BAKU_DOKUMEN"), eq(99L));
        verify(jdbc, atLeastOnce()).update(startsWith("DELETE FROM BCSYS.TB_BCBAHAN_BAKU_TARIF"), eq(99L));
        verify(jdbc, atLeastOnce()).update(startsWith("DELETE FROM BCSYS.TB_BCBAHAN_BAKU"), eq(99L));
        verify(jdbc, atLeastOnce()).update(startsWith("DELETE FROM BCSYS.TB_BCBARANG"), eq(99L));
        verify(jdbc, atLeastOnce()).update(startsWith("DELETE FROM BCSYS.TB_BCENTITAS"), eq(99L));
        verify(jdbc, atLeastOnce()).update(startsWith("DELETE FROM BCSYS.TB_BCKEMASAN"), eq(99L));
        verify(jdbc, atLeastOnce()).update(startsWith("DELETE FROM BCSYS.TB_BCPENGANGKUT"), eq(99L));
        verify(jdbc, atLeastOnce()).update(startsWith("DELETE FROM BCSYS.TB_BCDOKUMEN_PELENGKAP"), eq(99L));
        verify(jdbc, atLeastOnce()).update(startsWith("DELETE FROM BCSYS.TB_BCPUNGUTAN"), eq(99L));
        verify(jdbc, atLeastOnce()).update(startsWith("DELETE FROM BCSYS.TB_BCJAMINAN"), eq(99L));
        verify(jdbc, atLeastOnce()).update(startsWith("DELETE FROM BCSYS.TB_BCBANK_DEVISA"), eq(99L));
        verify(jdbc, atLeastOnce()).update(startsWith("DELETE FROM BCSYS.TB_BCKESIAPAN_BARANG"), eq(99L));
        verify(jdbc, atLeastOnce()).update(startsWith("DELETE FROM BCSYS.TB_BCKONTAINER"), eq(99L));
        verify(jdbc, atLeastOnce()).update(startsWith("DELETE FROM BCSYS.TB_BCHEAD"), eq(99L));
    }

    @Test
    void deleteCascadeReturnsFalseWhenHeaderNotFound() {
        when(jdbc.update(anyString(), any(Object.class))).thenReturn(0);
        assertFalse(service.deleteCascade(404L));
    }

    @Test
    void submitBatchReturnsListOfInsertedIds() {
        when(persistence.insertRow(eq(BcTable.DOKUMEN_HEADER), any()))
                .thenReturn(1L, 2L, 3L);

        List<Map<String, Object>> payloads = List.of(
                Map.of("a", 1), Map.of("b", 2), Map.of("c", 3));
        List<Long> ids = service.submitBatch(BcType.BC30, payloads);
        assertEquals(3, ids.size());
    }

    @Test
    void replaceDeletesOldTreeAndStoresReplacementInOneOperation() {
        when(jdbc.update(anyString(), any(Object.class))).thenReturn(1);
        when(persistence.insertRow(eq(BcTable.DOKUMEN_HEADER), any())).thenReturn(101L);

        Map<String, Object> result = service.replace(
                99L, BcType.BC40, Map.of("nomorAju", "AJU-1"), false, false);

        assertEquals(99L, result.get("replacedId"));
        assertEquals(101L, result.get("id"));
        assertEquals(true, result.get("updated"));
        verify(jdbc).update(startsWith("DELETE FROM BCSYS.TB_BCHEAD"), eq(99L));
        verify(persistence).insertRow(eq(BcTable.DOKUMEN_HEADER), any());
    }
}
