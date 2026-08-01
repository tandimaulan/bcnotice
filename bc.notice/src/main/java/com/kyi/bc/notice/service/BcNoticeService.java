package com.kyi.bc.notice.service;

import com.kyi.bc.notice.dto.ValidationResult;
import com.kyi.bc.notice.model.BcType;
import com.kyi.bc.notice.repository.BcDocumentQueryService;
import com.kyi.bc.notice.utils.JdbcResultMapper;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class BcNoticeService {
    private final BcDocumentService documentService;
    private final BcDocumentQueryService queryService;
    private final CeisaClient ceisaClient;
    private final CeisaSchemaValidationService schemaValidationService;

    public BcNoticeService(BcDocumentService documentService,
                           BcDocumentQueryService queryService,
                           @Lazy CeisaClient ceisaClient,
                           CeisaSchemaValidationService schemaValidationService) {
        this.documentService = documentService;
        this.queryService = queryService;
        this.ceisaClient = ceisaClient;
        this.schemaValidationService = schemaValidationService;
    }

    public Map<String, Object> submit(BcType type, Map<String, Object> payload, boolean isFinal, boolean isRevision) {
        Map<String, Object> normalized = preparePayload(type, payload);
        normalized.put("status", isFinal ? "Submitted" : "Draft");
        schemaValidationService.validateOrThrow(type, normalized);
        return documentService.submit(type, normalized, isFinal, isRevision);
    }

    public ValidationResult validate(BcType type, Map<String, Object> payload) {
        return schemaValidationService.validate(type, preparePayload(type, payload));
    }

    private Map<String, Object> preparePayload(BcType type, Map<String, Object> payload) {
        Map<String, Object> normalized = new LinkedHashMap<>(payload);
        normalized.put("kodeDokumen", type.kode());
        if (type == BcType.BC40) {
            normalized.putIfAbsent("asalData", "S");
            normalizeBc40Collections(normalized);
        }
        if (normalized.get("seri") == null) {
            normalized.put("seri", 1);
        }
        if (normalized.get("tanggalTtd") == null && normalized.get("tanggalAju") != null) {
            normalized.put("tanggalTtd", normalized.get("tanggalAju"));
        }
        generateTechnicalFields(type, normalized);
        return normalized;
    }

    /**
     * Completes CEISA technical sequence fields that are not business inputs in
     * an arrival notice. Explicit values supplied by the caller are preserved.
     */
    private void normalizeBc40Collections(Map<String, Object> payload) {
        sequence(payload, "entitas", "seriEntitas");
        sequence(payload, "dokumen", "seriDokumen");
        sequence(payload, "pengangkut", "seriPengangkut");
        sequence(payload, "kemasan", "seriKemasan");
        sequence(payload, "kontainer", "seriKontainer");
        sequence(payload, "barang", "seriBarang");

        Object value = payload.get("barang");
        if (!(value instanceof List<?> items)) return;
        for (Object item : items) {
            if (!(item instanceof Map<?, ?> raw)) continue;
            @SuppressWarnings("unchecked")
            Map<String, Object> barang = (Map<String, Object>) raw;
            Object tarifValue = barang.get("barangTarif");
            if (!(tarifValue instanceof List<?> tariffs)) continue;
            List<Map<String, Object>> normalizedTariffs = new java.util.ArrayList<>();
            for (Object tariff : tariffs) {
                if (tariff instanceof Map<?, ?> tariffRaw) {
                    Map<String, Object> tariffMap = new LinkedHashMap<>();
                    tariffRaw.forEach((key, tariffValueItem) ->
                            tariffMap.put(String.valueOf(key), tariffValueItem));
                    tariffMap.putIfAbsent("seriBarang", barang.get("seriBarang"));
                    normalizedTariffs.add(tariffMap);
                }
            }
            barang.put("barangTarif", normalizedTariffs);
        }
    }

    private void sequence(Map<String, Object> payload, String collection, String field) {
        Object value = payload.get(collection);
        if (!(value instanceof List<?> items)) return;
        List<Map<String, Object>> normalizedItems = new java.util.ArrayList<>();
        for (int index = 0; index < items.size(); index++) {
            Object item = items.get(index);
            if (item instanceof Map<?, ?> raw) {
                Map<String, Object> map = new LinkedHashMap<>();
                raw.forEach((key, itemValue) -> map.put(String.valueOf(key), itemValue));
                map.putIfAbsent(field, index + 1);
                normalizedItems.add(map);
            }
        }
        payload.put(collection, normalizedItems);
    }

    private void generateTechnicalFields(BcType type, Map<String, Object> payload) {
        generateIds(payload, "dokumen", "idDokumen", false);
        generateIds(payload, "pengangkut", "idPengangkut", type == BcType.BC41);
        generateIds(payload, "jaminan", "idJaminan", false);
    }

    private void generateIds(Map<String, Object> payload, String collection, String field, boolean numeric) {
        Object value = payload.get(collection);
        if (!(value instanceof List<?> items)) return;
        List<Map<String, Object>> generated = new java.util.ArrayList<>();
        for (int index = 0; index < items.size(); index++) {
            Object item = items.get(index);
            if (!(item instanceof Map<?, ?> raw)) continue;
            Map<String, Object> map = new LinkedHashMap<>();
            raw.forEach((key, itemValue) -> map.put(String.valueOf(key), itemValue));
            if (map.get(field) == null || map.get(field) instanceof String text && text.isBlank()) {
                map.put(field, numeric ? index + 1 : UUID.randomUUID().toString());
            }
            generated.add(map);
        }
        payload.put(collection, generated);
    }

    public List<Map<String, Object>> list(BcType type, String query) {
        return queryService.listHeaders(type.kode(), query).stream()
                .map(JdbcResultMapper::toCamelCase)
                .toList();
    }

    public List<Map<String, Object>> list(List<BcType> types, String query) {
        return types.stream()
                .flatMap(type -> list(type, query).stream())
                .sorted((left, right) -> String.valueOf(right.get("createdAt"))
                        .compareTo(String.valueOf(left.get("createdAt"))))
                .toList();
    }

    public Optional<Map<String, Object>> getByNomorAju(String nomorAju) {
        Map<String, Object> header = queryService.getHeaderByNomorAju(nomorAju);
        if (header == null) return Optional.empty();
        Number id = (Number) header.get("ID");
        return Optional.of(queryService.getFullDocument(id.longValue()));
    }

    public Optional<Map<String, Object>> getByNomorAju(BcType type, String nomorAju) {
        Map<String, Object> header = queryService.getHeaderByNomorAju(nomorAju, type.kode());
        if (header == null) return Optional.empty();
        Number id = (Number) header.get("ID");
        return Optional.of(queryService.getFullDocument(id.longValue()));
    }

    public Optional<Map<String, Object>> update(BcType type, String nomorAju,
                                                 Map<String, Object> payload) {
        return replace(type, nomorAju, payload, false);
    }

    public Optional<Map<String, Object>> revise(BcType type, String nomorAju,
                                                 Map<String, Object> payload) {
        return replace(type, nomorAju, payload, true);
    }

    private Optional<Map<String, Object>> replace(BcType type, String nomorAju,
                                                   Map<String, Object> payload,
                                                   boolean revision) {
        Map<String, Object> header = queryService.getHeaderByNomorAju(nomorAju, type.kode());
        if (header == null) return Optional.empty();
        Map<String, Object> normalized = new LinkedHashMap<>(payload);
        normalized.put("nomorAju", nomorAju);
        normalized.put("kodeDokumen", type.kode());
        if (normalized.get("seri") == null) normalized.put("seri", 1);
        if (normalized.get("tanggalTtd") == null && normalized.get("tanggalAju") != null) {
            normalized.put("tanggalTtd", normalized.get("tanggalAju"));
        }
        generateTechnicalFields(type, normalized);
        schemaValidationService.validateOrThrow(type, normalized);
        Number id = (Number) header.get("ID");
        return Optional.of(documentService.replace(id.longValue(), type, normalized, false, revision));
    }

    public Optional<Map<String, Object>> getById(long id) {
        Map<String, Object> header = queryService.getHeaderById(id);
        if (header == null) return Optional.empty();
        return Optional.of(JdbcResultMapper.toCamelCase(queryService.getFullDocument(id)));
    }

    public Optional<Map<String, Object>> getById(BcType type, long id) {
        Map<String, Object> header = queryService.getHeaderById(id);
        if (header == null || !type.kode().equals(String.valueOf(header.get("KODE_DOKUMEN")))) {
            return Optional.empty();
        }
        return Optional.of(JdbcResultMapper.toCamelCase(queryService.getFullDocument(id)));
    }

    public Optional<Map<String, Object>> updateById(BcType type, long id,
                                                      Map<String, Object> payload) {
        return replaceById(type, id, payload, false);
    }

    public Optional<Map<String, Object>> finalizeById(BcType type, long id,
                                                        Map<String, Object> payload) {
        return replaceById(type, id, payload, true);
    }

    private Optional<Map<String, Object>> replaceById(BcType type, long id,
                                                       Map<String, Object> payload,
                                                       boolean isFinal) {
        Map<String, Object> header = queryService.getHeaderById(id);
        if (header == null || !type.kode().equals(String.valueOf(header.get("KODE_DOKUMEN")))) {
            return Optional.empty();
        }
        Map<String, Object> normalized = preparePayload(type, payload);
        normalized.put("status", isFinal ? "Submitted" : "Draft");
        schemaValidationService.validateOrThrow(type, normalized);
        return Optional.of(documentService.replace(id, type, normalized, isFinal, false));
    }

    public boolean deleteById(BcType type, long id) {
        Map<String, Object> header = queryService.getHeaderById(id);
        return header != null
                && type.kode().equals(String.valueOf(header.get("KODE_DOKUMEN")))
                && documentService.deleteCascade(id);
    }

    public Map<String, Object> getStatus(String nomorAju) {
        if (ceisaClient == null) {
            return Map.of("error", "CEISA client not configured", "nomorAju", nomorAju);
        }
        try {
            return ceisaClient.getStatusByNomorAju(nomorAju);
        } catch (Exception ex) {
            Map<String, Object> err = new LinkedHashMap<>();
            err.put("error", ex.getMessage());
            err.put("nomorAju", nomorAju);
            return err;
        }
    }

    public byte[] getFormulirPdf(String nomorAju, boolean finalVersion) {
        return ceisaClient == null ? new byte[0] : ceisaClient.getFormulirPdf(nomorAju, finalVersion);
    }

    public boolean deleteByNomorAju(String nomorAju) {
        Map<String, Object> header = queryService.getHeaderByNomorAju(nomorAju);
        if (header == null) return false;
        Number id = (Number) header.get("ID");
        return documentService.deleteCascade(id.longValue());
    }

    public boolean deleteByNomorAju(BcType type, String nomorAju) {
        Map<String, Object> header = queryService.getHeaderByNomorAju(nomorAju, type.kode());
        if (header == null) return false;
        Number id = (Number) header.get("ID");
        return documentService.deleteCascade(id.longValue());
    }
}
