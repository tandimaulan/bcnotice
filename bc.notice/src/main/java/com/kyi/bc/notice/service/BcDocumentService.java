package com.kyi.bc.notice.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.context.annotation.Lazy;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.kyi.bc.notice.config.CeisaProperties;
import com.kyi.bc.notice.model.BcTable;
import com.kyi.bc.notice.model.BcType;
import com.kyi.bc.notice.repository.BcPersistence;

@Service
public class BcDocumentService {
    private final BcPersistence persistence;
    private final JdbcTemplate jdbc;
    private final CeisaClient ceisaClient;
    private final CeisaProperties ceisaProperties;
    private final CeisaSchemaValidationService schemaValidationService;

    public BcDocumentService(BcPersistence persistence,
                              JdbcTemplate jdbc,
                              @Lazy CeisaClient ceisaClient,
                              @Lazy CeisaProperties ceisaProperties,
                               CeisaSchemaValidationService schemaValidationService) {
        this.persistence = persistence;
        this.jdbc = jdbc;
        this.ceisaClient = ceisaClient;
        this.ceisaProperties = ceisaProperties;
        this.schemaValidationService = schemaValidationService;
    }

    @Transactional
    public Map<String, Object> submit(BcType type, Map<String, Object> payload, boolean isFinal, boolean isRevision) {
        schemaValidationService.validateOrThrow(type, payload);
        long headerId = persistence.insertRow(BcTable.DOKUMEN_HEADER, payload);
        persistHeaderChildren(type, headerId, payload);

        Map<String, Object> response = new java.util.LinkedHashMap<>();
        response.put("id", headerId);
        response.put("nomorAju", payload.get("nomorAju"));
        response.put("kodeDokumen", payload.get("kodeDokumen"));
        response.put("localStored", true);

        if (shouldForwardToCeisa()) {
            try {
                Map<String, Object> ceisaResponse = ceisaClient.kirimDokumen(payload, isFinal, isRevision);
                response.put("ceisaResponse", ceisaResponse);
                response.put("ceisaIdHeader", ceisaResponse.get("idHeader"));
                response.put("ceisaStatus", ceisaResponse.get("status"));
                response.put("ceisaMessage", ceisaResponse.get("message"));
                response.put("forwarded", true);
            } catch (Exception ex) {
                response.put("forwarded", false);
                response.put("forwardError", ex.getMessage());
            }
        }
        return response;
    }

    private boolean shouldForwardToCeisa() {
        return ceisaClient != null && ceisaProperties != null && ceisaProperties.isForwardToCeisa();
    }

    public List<Long> submitBatch(BcType type, List<Map<String, Object>> payloads) {
        List<Long> ids = new ArrayList<>();
        for (Map<String, Object> p : payloads) {
            Map<String, Object> r = submit(type, p, false, false);
            ids.add(r.containsKey("id") ? ((Number) r.get("id")).longValue() : 0L);
        }
        return ids;
    }

    @Transactional
    public Map<String, Object> replace(long headerId, BcType type,
                                       Map<String, Object> payload,
                                       boolean isFinal, boolean isRevision) {
        if (!deleteCascade(headerId)) {
            throw new IllegalArgumentException("BC document not found: " + headerId);
        }
        Map<String, Object> response = submit(type, payload, isFinal, isRevision);
        response.put("replacedId", headerId);
        response.put("updated", true);
        return response;
    }

    @Transactional
    public boolean deleteCascade(long headerId) {
        jdbc.update("DELETE FROM BCSYS.TB_BCBAHAN_BAKU_DOKUMEN WHERE ID_BAHANBAKU IN (SELECT ID_BAHANBAKU FROM BCSYS.TB_BCBAHAN_BAKU WHERE ID_BARANG IN (SELECT ID_BARANG FROM BCSYS.TB_BCBARANG WHERE ID = ?))", headerId);
        jdbc.update("DELETE FROM BCSYS.TB_BCBAHAN_BAKU_TARIF WHERE ID_BAHANBAKU IN (SELECT ID_BAHANBAKU FROM BCSYS.TB_BCBAHAN_BAKU WHERE ID_BARANG IN (SELECT ID_BARANG FROM BCSYS.TB_BCBARANG WHERE ID = ?))", headerId);
        jdbc.update("DELETE FROM BCSYS.TB_BCBAHAN_BAKU WHERE ID_BARANG IN (SELECT ID_BARANG FROM BCSYS.TB_BCBARANG WHERE ID = ?)", headerId);
        jdbc.update("DELETE FROM BCSYS.TB_BCBARANG_SPEK_KHUSUS WHERE ID_BARANG IN (SELECT ID_BARANG FROM BCSYS.TB_BCBARANG WHERE ID = ?)", headerId);
        jdbc.update("DELETE FROM BCSYS.TB_BCBARANG_PEMILIK WHERE ID_BARANG IN (SELECT ID_BARANG FROM BCSYS.TB_BCBARANG WHERE ID = ?)", headerId);
        jdbc.update("DELETE FROM BCSYS.TB_BCBARANG_DOKUMEN WHERE ID_BARANG IN (SELECT ID_BARANG FROM BCSYS.TB_BCBARANG WHERE ID = ?)", headerId);
        jdbc.update("DELETE FROM BCSYS.TB_BCBARANG_TARIF WHERE ID_BARANG IN (SELECT ID_BARANG FROM BCSYS.TB_BCBARANG WHERE ID = ?)", headerId);
        jdbc.update("DELETE FROM BCSYS.TB_BCBARANG WHERE ID = ?", headerId);
        jdbc.update("DELETE FROM BCSYS.TB_BCJAMINAN WHERE ID = ?", headerId);
        jdbc.update("DELETE FROM BCSYS.TB_BCPUNGUTAN WHERE ID = ?", headerId);
        jdbc.update("DELETE FROM BCSYS.TB_BCBANK_DEVISA WHERE ID = ?", headerId);
        jdbc.update("DELETE FROM BCSYS.TB_BCKESIAPAN_BARANG WHERE ID = ?", headerId);
        jdbc.update("DELETE FROM BCSYS.TB_BCKONTAINER WHERE ID = ?", headerId);
        jdbc.update("DELETE FROM BCSYS.TB_BCKEMASAN WHERE ID = ?", headerId);
        jdbc.update("DELETE FROM BCSYS.TB_BCPENGANGKUT WHERE ID = ?", headerId);
        jdbc.update("DELETE FROM BCSYS.TB_BCDOKUMEN_PELENGKAP WHERE ID = ?", headerId);
        jdbc.update("DELETE FROM BCSYS.TB_BCENTITAS WHERE ID = ?", headerId);
        return jdbc.update("DELETE FROM BCSYS.TB_BCHEAD WHERE ID = ?", headerId) > 0;
    }

    private void persistHeaderChildren(BcType type, long headerId, Map<String, Object> payload) {
        persistence.insertChildren(BcTable.ENTITAS, headerId, BcPersistence.asList(payload.get("entitas")));
        persistence.insertChildren(BcTable.KEMASAN, headerId, BcPersistence.asList(payload.get("kemasan")));
        persistence.insertChildren(BcTable.KONTAINER, headerId, BcPersistence.asList(payload.get("kontainer")));
        persistence.insertChildren(BcTable.PENGANGKUT, headerId, BcPersistence.asList(payload.get("pengangkut")));
        persistence.insertChildren(BcTable.PELENGKAP, headerId, BcPersistence.asList(payload.get("dokumen")));
        persistence.insertChildren(BcTable.PUNGUTAN, headerId, BcPersistence.asList(payload.get("pungutan")));
        persistence.insertChildren(BcTable.JAMINAN, headerId, BcPersistence.asList(payload.get("jaminan")));
        persistence.insertChildren(BcTable.BANK_DEVISA, headerId, BcPersistence.asList(payload.get("bankDevisa")));
        persistence.insertChildren(BcTable.KESIAPAN_BARANG, headerId, BcPersistence.asList(payload.get("kesiapanBarang")));

        List<Map<String, Object>> barang = BcPersistence.asList(payload.get("barang"));
        List<Long> barangIds = new ArrayList<>();
        for (Map<String, Object> b : barang) {
            Map<String, Object> barangData = new java.util.LinkedHashMap<>(b);
            barangData.put("ID", headerId);
            long barangId = persistence.insertRow(BcTable.BARANG, barangData);
            barangIds.add(barangId);
        }

        for (int i = 0; i < barang.size(); i++) {
            Map<String, Object> b = barang.get(i);
            long barangId = barangIds.get(i);
            persistBarangChildren(type, headerId, barangId, b);
        }
    }

    private void persistBarangChildren(BcType type, long headerId, long barangId,
                                       Map<String, Object> barang) {
        persistence.insertChildren(BcTable.BARANG_TARIF, barangId,
                withHeaderId(headerId, BcPersistence.asList(barang.get("barangTarif"))));
        persistence.insertChildren(BcTable.BARANG_DOKUMEN, barangId,
                withHeaderId(headerId, BcPersistence.asList(barang.get("barangDokumen"))));
        if (type == BcType.BC30) {
            persistence.insertChildren(BcTable.BARANG_SPEK_KHUSUS, barangId,
                    withHeaderId(headerId, BcPersistence.asList(barang.get("barangSpekKhusus"))));
            persistence.insertChildren(BcTable.BARANG_PEMILIK, barangId,
                    withHeaderId(headerId, BcPersistence.asList(barang.get("barangPemilik"))));
        }

        List<Map<String, Object>> bahanBaku = BcPersistence.asList(barang.get("bahanBaku"));
        if (bahanBaku.isEmpty()) return;
        List<Long> bbIds = new ArrayList<>();
        for (Map<String, Object> bb : bahanBaku) {
            Map<String, Object> bbData = new java.util.LinkedHashMap<>(bb);
            // Set logical links required by the database diagram.
            bbData.put("ID_BARANG", barangId);
            bbData.put("ID", headerId);
            long bbId = persistence.insertRow(BcTable.BAHAN_BAKU, bbData);
            bbIds.add(bbId);
        }

        for (int i = 0; i < bahanBaku.size(); i++) {
            Map<String, Object> bb = bahanBaku.get(i);
            long bbId = bbIds.get(i);
            List<Map<String, Object>> tarif = withDocumentLinks(
                    headerId, barangId, BcPersistence.asList(bb.get("bahanBakuTarif")));
            List<Map<String, Object>> dokumen = withDocumentLinks(
                    headerId, barangId, BcPersistence.asList(bb.get("bahanBakuDokumen")));
            persistence.insertChildren(BcTable.BAHAN_BAKU_TARIF, bbId, tarif);
            persistence.insertChildren(BcTable.BAHAN_BAKU_DOKUMEN, bbId, dokumen);
        }
    }

    private List<Map<String, Object>> withHeaderId(long headerId, List<Map<String, Object>> items) {
        List<Map<String, Object>> result = new ArrayList<>();
        for (Map<String, Object> item : items) {
            Map<String, Object> copy = new java.util.LinkedHashMap<>(item);
            copy.put("ID", headerId);
            result.add(copy);
        }
        return result;
    }

    private List<Map<String, Object>> withDocumentLinks(long headerId, long barangId,
                                                         List<Map<String, Object>> items) {
        List<Map<String, Object>> result = withHeaderId(headerId, items);
        result.forEach(item -> item.put("ID_BARANG", barangId));
        return result;
    }
}
