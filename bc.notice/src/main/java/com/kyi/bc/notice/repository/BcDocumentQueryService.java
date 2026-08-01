package com.kyi.bc.notice.repository;


import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

@Service
public class BcDocumentQueryService {
    private final JdbcTemplate jdbc;

    public BcDocumentQueryService(JdbcTemplate jdbc) { this.jdbc = jdbc; }

        public List<Map<String, Object>> listHeaders(String kodeDokumen, String query) {
        StringBuilder sql = new StringBuilder(
                "SELECT ID, NOMOR_AJU, KODE_DOKUMEN, ASAL_DATA, NAMA_TTD, JABATAN_TTD, " +
                "KOTA_TTD, TANGGAL_AJU, TANGGAL_TTD, TANGGAL_TIBA, TANGGAL_EKSPOR, " +
                "NILAI_BARANG, KODE_VALUTA, BRUTO, NETTO, JUMLAH_KONTAINER, " +
                "SERI, KODE_KANTOR, CREATED_AT, UPDATED_AT, " +  // Remove STATUS from here
                "(SELECT COUNT(*) FROM BCSYS.TB_BCBARANG B WHERE B.ID = H.ID) AS ITEM_COUNT " +
                "FROM BCSYS.TB_BCHEAD H WHERE 1=1");
        List<Object> params = new ArrayList<>();
        if (kodeDokumen != null && !kodeDokumen.isBlank()) {
                sql.append(" AND KODE_DOKUMEN = ?");
                params.add(kodeDokumen);
        }
        if (query != null && !query.isBlank()) {
                sql.append(" AND (NOMOR_AJU LIKE ? OR NAMA_TTD LIKE ?)");
                String pattern = "%" + query + "%";
                params.add(pattern);
                params.add(pattern);
        }
        sql.append(" ORDER BY CREATED_AT DESC");
        return jdbc.queryForList(sql.toString(), params.toArray());
        }
    public Map<String, Object> getHeaderByNomorAju(String nomorAju) {
        List<Map<String, Object>> rows = jdbc.queryForList(
                "SELECT * FROM BCSYS.TB_BCHEAD WHERE NOMOR_AJU = ?", nomorAju);
        return rows.isEmpty() ? null : rows.get(0);
    }

    public Map<String, Object> getHeaderByNomorAju(String nomorAju, String kodeDokumen) {
        List<Map<String, Object>> rows = jdbc.queryForList(
                "SELECT * FROM BCSYS.TB_BCHEAD WHERE NOMOR_AJU = ? AND KODE_DOKUMEN = ?",
                nomorAju, kodeDokumen);
        return rows.isEmpty() ? null : rows.get(0);
    }

    public Map<String, Object> getHeaderById(long id) {
        List<Map<String, Object>> rows = jdbc.queryForList(
                "SELECT * FROM BCSYS.TB_BCHEAD WHERE ID = ?", id);
        return rows.isEmpty() ? null : rows.get(0);
    }

    public Map<String, Object> getFullDocument(long headerId) {
        Map<String, Object> header = jdbc.queryForList(
                "SELECT * FROM BCSYS.TB_BCHEAD WHERE ID = ?", headerId)
                .stream().findFirst().orElse(null);
        if (header == null) return null;

        Map<String, Object> doc = new LinkedHashMap<>(header);
        doc.put("entitas", jdbc.queryForList(
                "SELECT * FROM BCSYS.TB_BCENTITAS WHERE ID = ? ORDER BY SERI_ENTITAS",
                headerId));
        doc.put("kemasan", jdbc.queryForList(
                "SELECT * FROM BCSYS.TB_BCKEMASAN WHERE ID = ? ORDER BY SERI_KEMASAN",
                headerId));
        doc.put("kontainer", jdbc.queryForList(
                "SELECT * FROM BCSYS.TB_BCKONTAINER WHERE ID = ? ORDER BY SERI_KONTAINER",
                headerId));
        doc.put("pengangkut", jdbc.queryForList(
                "SELECT * FROM BCSYS.TB_BCPENGANGKUT WHERE ID = ? ORDER BY SERI_PENGANGKUT",
                headerId));
        doc.put("dokumen", jdbc.queryForList(
                "SELECT * FROM BCSYS.TB_BCDOKUMEN_PELENGKAP WHERE ID = ? ORDER BY SERI_DOKUMEN",
                headerId));
        doc.put("pungutan", jdbc.queryForList(
                "SELECT * FROM BCSYS.TB_BCPUNGUTAN WHERE ID = ?",
                headerId));
        doc.put("jaminan", jdbc.queryForList(
                "SELECT * FROM BCSYS.TB_BCJAMINAN WHERE ID = ?",
                headerId));
        doc.put("bankDevisa", jdbc.queryForList(
                "SELECT * FROM BCSYS.TB_BCBANK_DEVISA WHERE ID = ? ORDER BY SERI_BANK",
                headerId));
        doc.put("kesiapanBarang", jdbc.queryForList(
                "SELECT * FROM BCSYS.TB_BCKESIAPAN_BARANG WHERE ID = ?",
                headerId));

        List<Map<String, Object>> barangList = jdbc.queryForList(
                "SELECT * FROM BCSYS.TB_BCBARANG WHERE ID = ? ORDER BY SERI_BARANG",
                headerId);
        for (Map<String, Object> barang : barangList) {
            Number barangId = (Number) barang.get("ID_BARANG");
            barang.put("barangTarif", jdbc.queryForList(
                    "SELECT * FROM BCSYS.TB_BCBARANG_TARIF WHERE ID_BARANG = ? ORDER BY SERI_BARANG",
                    barangId));
            barang.put("barangDokumen", jdbc.queryForList(
                    "SELECT * FROM BCSYS.TB_BCBARANG_DOKUMEN WHERE ID_BARANG = ? ORDER BY SERI_DOKUMEN",
                    barangId));
            barang.put("barangSpekKhusus", jdbc.queryForList(
                    "SELECT * FROM BCSYS.TB_BCBARANG_SPEK_KHUSUS WHERE ID_BARANG = ? ORDER BY SERI_BARANG_SPEK_KHUSUS",
                    barangId));
            barang.put("barangPemilik", jdbc.queryForList(
                    "SELECT * FROM BCSYS.TB_BCBARANG_PEMILIK WHERE ID_BARANG = ? ORDER BY SERI_ENTITAS",
                    barangId));
            List<Map<String, Object>> bbList = jdbc.queryForList(
                    "SELECT * FROM BCSYS.TB_BCBAHAN_BAKU WHERE ID_BARANG = ? ORDER BY SERI_BAHAN_BAKU",
                    barangId);
            for (Map<String, Object> bb : bbList) {
                Number bbId = (Number) bb.get("ID_BAHANBAKU");
                bb.put("bahanBakuTarif", jdbc.queryForList(
                        "SELECT * FROM BCSYS.TB_BCBAHAN_BAKU_TARIF WHERE ID_BAHANBAKU = ? ORDER BY SERI_BAHAN_BAKU",
                        bbId));
                bb.put("bahanBakuDokumen", jdbc.queryForList(
                        "SELECT * FROM BCSYS.TB_BCBAHAN_BAKU_DOKUMEN WHERE ID_BAHANBAKU = ? ORDER BY SERI_DOKUMEN",
                        bbId));
            }
            barang.put("bahanBaku", bbList);
        }
        doc.put("barang", barangList);
        return doc;
    }
}
