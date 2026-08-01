package com.kyi.bc.notice.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.kyi.bc.notice.model.BcType;
import com.kyi.bc.notice.repository.BcDocumentQueryService;

import static org.mockito.Mockito.mock;

class BcNoticeServiceTest {

    private BcDocumentService documentService = mock(BcDocumentService.class);
    private BcDocumentQueryService queryService = mock(BcDocumentQueryService.class);
    private CeisaClient ceisaClient = mock(CeisaClient.class);
    private CeisaSchemaValidationService schemaValidationService = mock(CeisaSchemaValidationService.class);
    private BcNoticeService noticeService = new BcNoticeService(
            documentService, queryService, ceisaClient, schemaValidationService);


    @Test
    void submitForcesKodeDokumenFromBcType() {
        Map<String, Object> payload = new java.util.HashMap<>();
        when(documentService.submit(any(), any(), anyBoolean(), anyBoolean()))
                .thenReturn(Map.of("id", 1L, "nomorAju", "12345"));

        noticeService.submit(BcType.BC30, payload, false, false);

        ArgumentCaptor<Map<String, Object>> captor = ArgumentCaptor.forClass(Map.class);
        verify(documentService).submit(any(), captor.capture(), anyBoolean(), anyBoolean());
        assertEquals("30", captor.getValue().get("kodeDokumen"));
    }

    @Test
    void submitOverridesMismatchedKodeDokumen() {
        Map<String, Object> payload = new java.util.HashMap<>();
        payload.put("kodeDokumen", "99");
        when(documentService.submit(any(), any(), anyBoolean(), anyBoolean()))
                .thenReturn(Map.of("id", 1L));

        noticeService.submit(BcType.BC30, payload, false, false);

        ArgumentCaptor<Map<String, Object>> captor = ArgumentCaptor.forClass(Map.class);
        verify(documentService).submit(any(), captor.capture(), anyBoolean(), anyBoolean());
        assertEquals("30", captor.getValue().get("kodeDokumen"));
    }

    @Test
    void submitDefaultsSeriAndTanggalTtd() {
        Map<String, Object> payload = new java.util.HashMap<>();
        payload.put("tanggalAju", "2026-07-27");
        when(documentService.submit(any(), any(), anyBoolean(), anyBoolean()))
                .thenReturn(Map.of("id", 1L));

        noticeService.submit(BcType.BC23, payload, false, false);

        ArgumentCaptor<Map<String, Object>> captor = ArgumentCaptor.forClass(Map.class);
        verify(documentService).submit(any(), captor.capture(), anyBoolean(), anyBoolean());
        Map<String, Object> captured = captor.getValue();
        assertEquals(1, captured.get("seri"));
        assertEquals("2026-07-27", captured.get("tanggalTtd"));
        assertEquals("23", captured.get("kodeDokumen"));
    }

    @Test
    void submitGeneratesTechnicalPayloadIds() {
        Map<String, Object> payload = new java.util.HashMap<>();
        payload.put("dokumen", List.of(Map.of("kodeDokumen", "380")));
        payload.put("pengangkut", List.of(Map.of("kodeCaraAngkut", "3")));
        payload.put("jaminan", List.of(Map.of("nomorJaminan", "J-1")));
        payload.put("pungutan", List.of(Map.of("kodeJenisPungutan", "BM")));
        when(documentService.submit(any(), any(), anyBoolean(), anyBoolean()))
                .thenReturn(Map.of("id", 1L));

        noticeService.submit(BcType.BC261, payload, false, false);

        ArgumentCaptor<Map<String, Object>> captor = ArgumentCaptor.forClass(Map.class);
        verify(documentService).submit(any(), captor.capture(), anyBoolean(), anyBoolean());
        Map<String, Object> captured = captor.getValue();
        assertNotNull(((Map<?, ?>) ((List<?>) captured.get("dokumen")).getFirst()).get("idDokumen"));
        assertNotNull(((Map<?, ?>) ((List<?>) captured.get("pengangkut")).getFirst()).get("idPengangkut"));
        assertNotNull(((Map<?, ?>) ((List<?>) captured.get("jaminan")).getFirst()).get("idJaminan"));
        assertFalse(((Map<?, ?>) ((List<?>) captured.get("pungutan")).getFirst()).containsKey("idPungutan"));
    }

    @Test
    void submitGeneratesNumericBc41TransportId() {
        Map<String, Object> payload = new java.util.HashMap<>();
        payload.put("pengangkut", List.of(Map.of("namaPengangkut", "Truck")));
        when(documentService.submit(any(), any(), anyBoolean(), anyBoolean()))
                .thenReturn(Map.of("id", 1L));

        noticeService.submit(BcType.BC41, payload, false, false);

        ArgumentCaptor<Map<String, Object>> captor = ArgumentCaptor.forClass(Map.class);
        verify(documentService).submit(any(), captor.capture(), anyBoolean(), anyBoolean());
        Object id = ((Map<?, ?>) ((List<?>) captor.getValue().get("pengangkut")).getFirst()).get("idPengangkut");
        assertInstanceOf(Integer.class, id);
    }

    @Test
    void listDelegatesToQueryServiceWithKodeDokumen() {
        List<Map<String, Object>> expected = List.of(Map.of("ID", 1));
        when(queryService.listHeaders("30", "query")).thenReturn(expected);

        List<Map<String, Object>> result = noticeService.list(BcType.BC30, "query");
        assertEquals(List.of(Map.of("id", 1)), result);
        verify(queryService).listHeaders("30", "query");
    }

    @Test
    void getByNomorAjuReturnsEmptyWhenHeaderNotFound() {
        when(queryService.getHeaderByNomorAju("X")).thenReturn(null);
        assertTrue(noticeService.getByNomorAju("X").isEmpty());
    }

    @Test
    void getByNomorAjuReturnsFullDocumentWhenHeaderExists() {
        when(queryService.getHeaderByNomorAju("X"))
                .thenReturn(Map.of("ID", 42));
        when(queryService.getFullDocument(42L))
                .thenReturn(Map.of("ID", 42, "NOMOR_AJU", "X"));

        Optional<Map<String, Object>> result = noticeService.getByNomorAju("X");
        assertTrue(result.isPresent());
        assertEquals(42, result.get().get("ID"));
    }

    @Test
    void typedGetOnlyUsesMatchingDocumentType() {
        when(queryService.getHeaderByNomorAju("X", "40"))
                .thenReturn(Map.of("ID", 42));
        when(queryService.getFullDocument(42L)).thenReturn(Map.of("ID", 42));

        assertTrue(noticeService.getByNomorAju(BcType.BC40, "X").isPresent());
        verify(queryService).getHeaderByNomorAju("X", "40");
    }

    @Test
    void updateReplacesExistingBc40DocumentAndKeepsPathNomorAju() {
        when(queryService.getHeaderByNomorAju("AJU-1", "40"))
                .thenReturn(Map.of("ID", 12));
        when(documentService.replace(eq(12L), eq(BcType.BC40), anyMap(),
                eq(false), eq(false))).thenReturn(Map.of("updated", true));

        Optional<Map<String, Object>> result = noticeService.update(
                BcType.BC40, "AJU-1", Map.of("nomorAju", "OTHER"));

        assertTrue(result.isPresent());
        ArgumentCaptor<Map<String, Object>> captor = ArgumentCaptor.forClass(Map.class);
        verify(documentService).replace(eq(12L), eq(BcType.BC40), captor.capture(),
                eq(false), eq(false));
        assertEquals("AJU-1", captor.getValue().get("nomorAju"));
        assertEquals("40", captor.getValue().get("kodeDokumen"));
    }

    @Test
    void finalizingExistingDocumentForwardsAsFinalAndStoresSubmittedStatus() {
        when(queryService.getHeaderById(12L))
                .thenReturn(Map.of("ID", 12, "KODE_DOKUMEN", "40"));
        when(documentService.replace(eq(12L), eq(BcType.BC40), anyMap(),
                eq(true), eq(false))).thenReturn(Map.of("updated", true));

        assertTrue(noticeService.finalizeById(BcType.BC40, 12L, Map.of()).isPresent());

        ArgumentCaptor<Map<String, Object>> captor = ArgumentCaptor.forClass(Map.class);
        verify(documentService).replace(eq(12L), eq(BcType.BC40), captor.capture(),
                eq(true), eq(false));
        assertEquals("Submitted", captor.getValue().get("status"));
    }

    @Test
    void getStatusReturnsErrorWhenCeisaClientIsNull() {
        BcNoticeService serviceWithoutCeisa = new BcNoticeService(
                documentService, queryService, null, schemaValidationService);
        Map<String, Object> result = serviceWithoutCeisa.getStatus("12345");
        assertTrue(result.containsKey("error"));
        assertEquals("12345", result.get("nomorAju"));
    }

    @Test
    void getStatusPropagatesCeisaResponse() {
        Map<String, Object> ceisaResp = Map.of("dataStatus", List.of("ok"));
        when(ceisaClient.getStatusByNomorAju("12345")).thenReturn(ceisaResp);
        assertSame(ceisaResp, noticeService.getStatus("12345"));
    }

    @Test
    void getStatusSwallowsExceptionsAsErrorMap() {
        when(ceisaClient.getStatusByNomorAju("X"))
                .thenThrow(new RuntimeException("timeout"));
        Map<String, Object> result = noticeService.getStatus("X");
        assertEquals("timeout", result.get("error"));
        assertEquals("X", result.get("nomorAju"));
    }

    @Test
    void getFormulirPdfReturnsEmptyArrayWhenCeisaClientIsNull() {
        BcNoticeService serviceWithoutCeisa = new BcNoticeService(
                documentService, queryService, null, schemaValidationService);
        assertArrayEquals(new byte[0], serviceWithoutCeisa.getFormulirPdf("X", true));
    }

    @Test
    void deleteByNomorAjuReturnsFalseWhenHeaderNotFound() {
        when(queryService.getHeaderByNomorAju("X")).thenReturn(null);
        assertFalse(noticeService.deleteByNomorAju("X"));
    }

    @Test
    void deleteByNomorAjuReturnsTrueWhenCascadeSucceeds() {
        when(queryService.getHeaderByNomorAju("X")).thenReturn(Map.of("ID", 5));
        when(documentService.deleteCascade(5L)).thenReturn(true);
        assertTrue(noticeService.deleteByNomorAju("X"));
        verify(documentService).deleteCascade(5L);
    }
}
