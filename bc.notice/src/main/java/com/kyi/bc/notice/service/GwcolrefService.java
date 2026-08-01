package com.kyi.bc.notice.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class GwcolrefService {
    private static final String TABLE = "BCSYS.TB_GWCOLREF";
    private static final String SELECT_COLUMNS =
            "SELECT REF_NOB, REF_NO, NM_COL, NM_NOB, NM_NOS " +
            "FROM " + TABLE + " WHERE NM_COL = ?";

    private final JdbcTemplate jdbc;

    public GwcolrefService(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public List<Map<String, Object>> findCodes() {
        return jdbc.queryForList(
                "SELECT NM_COL AS KODE, MAX(NM_NOB) AS NAMA, COUNT(*) AS JUMLAH_DATA " +
                "FROM " + TABLE + " WHERE NM_COL IS NOT NULL " +
                "GROUP BY NM_COL ORDER BY NM_COL");
    }

    public List<Map<String, Object>> find(String column, String refNob, String query) {
        String normalizedColumn = requireText(column, "column").toUpperCase();
        StringBuilder sql = new StringBuilder(SELECT_COLUMNS);
        List<Object> params = new ArrayList<>();
        params.add(normalizedColumn);

        if (refNob != null && !refNob.isBlank()) {
            sql.append(" AND REF_NOB = ?");
            params.add(refNob.trim().toUpperCase());
        }
        if (query != null && !query.isBlank()) {
            sql.append(" AND (UPPER(NM_NOS) LIKE ? OR UPPER(REF_NO) LIKE ?)");
            String pattern = "%" + query.trim().toUpperCase() + "%";
            params.add(pattern);
            params.add(pattern);
        }
        sql.append(" ORDER BY ITEM_NO, REF_NO");
        return jdbc.queryForList(sql.toString(), params.toArray());
    }

    public Optional<Map<String, Object>> findOne(String refNob, String refNo) {
        List<Map<String, Object>> rows = jdbc.queryForList(
                "SELECT REF_NOB, REF_NO, NM_COL, NM_NOB, NM_NOS " +
                "FROM " + TABLE + " WHERE REF_NOB = ? AND REF_NO = ?",
                requireText(refNob, "refNob").toUpperCase(),
                requireText(refNo, "refNo").toUpperCase());
        return rows.stream().findFirst();
    }

    private String requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required");
        }
        return value.trim();
    }
}
