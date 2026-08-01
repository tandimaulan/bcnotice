package com.kyi.bc.notice.utils;

import com.kyi.bc.notice.exception.BcPayloadValidationException;
import com.kyi.bc.notice.model.BcType;

import org.junit.jupiter.api.Test;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BcPayloadValidatorTest {
    private final BcPayloadValidator validator = new BcPayloadValidator();

    @Test
    void everySupportedTypeHasAnEnforcedContract() {
        for (BcType type : BcType.values()) {
            BcPayloadValidationException exception = assertThrows(
                    BcPayloadValidationException.class,
                    () -> validator.validate(type, Map.of("kodeDokumen", type.kode())));
            assertTrue(exception.getErrors().stream().anyMatch(error -> error.contains("nomorAju")), type.name());
        }
    }

    @Test
    void rejectsMismatchedDocumentCodeAndInvalidDates() {
        Map<String, Object> payload = validBc33();
        payload.put("kodeDokumen", "30");
        payload.put("tanggalAju", "28-07-2026");

        BcPayloadValidationException exception = assertThrows(
                BcPayloadValidationException.class,
                () -> validator.validate(BcType.BC33, payload));

        assertTrue(exception.getErrors().contains("kodeDokumen harus 33"));
        assertTrue(exception.getErrors().contains("tanggalAju harus berformat YYYY-MM-DD"));
    }

    @Test
    void acceptsValidBc33Envelope() {
        assertDoesNotThrow(() -> validator.validate(BcType.BC33, validBc33()));
    }

    @Test
    void appliesBc30ConditionalRules() {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("kodeDokumen", "30");
        payload.put("kodeCaraBayar", "9");
        payload.put("flagBarkir", "T");

        BcPayloadValidationException exception = assertThrows(
                BcPayloadValidationException.class,
                () -> validator.validate(BcType.BC30, payload));

        assertTrue(exception.getErrors().contains("kodePembayar wajib diisi"));
        assertTrue(exception.getErrors().contains("flagCurah wajib diisi"));
    }

    @Test
    void acceptsBc40ArrivalNoticeExample() throws Exception {
        try (var stream = getClass().getResourceAsStream("/examples/bc40-arrival-notice.json")) {
            Map<String, Object> payload = new ObjectMapper().readValue(
                    stream, new TypeReference<Map<String, Object>>() {});
            assertDoesNotThrow(() -> validator.validate(BcType.BC40, payload));
        }
    }

    private Map<String, Object> validBc33() {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("asalData", "S");
        payload.put("kodeDokumen", "33");
        payload.put("kodeKantor", "050100");
        payload.put("nomorAju", "050133ABCDEF20260728000001");
        payload.put("seri", 1);
        payload.put("tanggalAju", "2026-07-28");
        payload.put("tanggalTtd", "2026-07-28");
        payload.put("barang", List.of(Map.of("seriBarang", 1)));
        payload.put("entitas", List.of(Map.of("kodeEntitas", "3", "seriEntitas", 1)));
        payload.put("kemasan", List.of(Map.of("seriKemasan", 1)));
        payload.put("dokumen", List.of(Map.of("seriDokumen", 1)));
        payload.put("pengangkut", List.of(Map.of("seriPengangkut", 1)));
        return payload;
    }
}
