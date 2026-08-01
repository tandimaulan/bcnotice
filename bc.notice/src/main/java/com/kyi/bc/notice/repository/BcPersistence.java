package com.kyi.bc.notice.repository;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import com.kyi.bc.notice.model.BcTable;

@Component
public class BcPersistence {
    private final JdbcTemplate jdbc;
    private final Map<String, Map<String, ColumnInfo>> cache = new ConcurrentHashMap<>();

    public BcPersistence(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public long insertRow(BcTable table, Map<String, Object> payload) {
        Map<String, ColumnInfo> columns = columnsOf(table);
        Map<String, Object> values = new LinkedHashMap<>();
        for (Map.Entry<String, Object> entry : payload.entrySet()) {
            String column = toColumn(entry.getKey());
            if (table.idColumn().equals(column)) continue;
            ColumnInfo info = columns.get(column);
            if (info == null) continue;
            Object converted = convert(entry.getValue(), info);
            if (converted != null) values.put(column, converted);
        }

        long sequenceValue;
        if (table.hasParentFk() && table.idColumn().equals(table.parentFkColumn())) {
            Object parentValue = values.get(table.parentFkColumn());
            if (!(parentValue instanceof Number number)) {
                throw new IllegalArgumentException("Missing parent key " + table.parentFkColumn()
                        + " for " + table.table());
            }
            sequenceValue = number.longValue();
        } else {
            sequenceValue = jdbc.queryForObject(
                    "SELECT BCSYS." + table.sequence() + ".NEXTVAL FROM DUAL", Long.class);
            values.put(table.idColumn(), sequenceValue);
        }
        if (values.isEmpty()) return sequenceValue;
        String columnsSql = String.join(", ", values.keySet());
        String marks = String.join(", ", Collections.nCopies(values.size(), "?"));
        jdbc.update("INSERT INTO BCSYS." + table.table() + " (" + columnsSql + ") VALUES (" + marks + ")",
                values.values().toArray());
        return sequenceValue;
    }

    public List<Long> insertChildren(BcTable table, long parentPkValue, List<Map<String, Object>> items) {
        List<Long> ids = new ArrayList<>();
        if (items == null) return ids;
        for (int i = 0; i < items.size(); i++) {
            Map<String, Object> data = new LinkedHashMap<>(items.get(i));
            if (table.hasParentFk()) {
                data.put(table.parentFkColumn(), parentPkValue);
            }
            if (table.hasParentFk() && !data.containsKey("ITEM_NO")) {
                data.put("ITEM_NO", i + 1);
            }
            ids.add(insertRow(table, data));
        }
        return ids;
    }

    public JdbcTemplate jdbc() { return jdbc; }

    public static List<Map<String, Object>> asList(Object value) {
        if (value == null) return List.of();
        if (value instanceof List<?> list) {
            List<Map<String, Object>> result = new ArrayList<>();
            for (Object item : list) {
                if (item instanceof Map<?, ?> m) result.add((Map<String, Object>) m);
            }
            return result;
        }
        return List.of();
    }

    private Object convert(Object value, ColumnInfo info) {
        if (value == null) return null;
        String text = value.toString().trim();
        if (text.isEmpty()) return null;
        return switch (info.dataType) {
            case "DATE" -> parseDate(text);
            case "TIMESTAMP" -> parseTimestamp(text);
            case "NUMBER" -> toNumber(text, info);
            case "CLOB" -> text;
            default -> text;
        };
    }

    private Date parseDate(String text) {
        try { return Date.valueOf(LocalDate.parse(text.substring(0, 10))); }
        catch (DateTimeParseException ignored) { return null; }
    }

    private Timestamp parseTimestamp(String text) {
        try {
            if (text.contains("T")) return Timestamp.from(OffsetDateTime.parse(text).toInstant());
            return Timestamp.from(OffsetDateTime.parse(text).toInstant());
        } catch (DateTimeParseException ex) {
            try { return Timestamp.valueOf(text.replace("T", " ")); }
            catch (DateTimeParseException ex2) { return null; }
        }
    }

    private Object toNumber(String text, ColumnInfo info) {
        if (info.scale != null && info.scale > 0) return new BigDecimal(text);
        try { return Long.valueOf(text); }
        catch (NumberFormatException ex) { return new BigDecimal(text); }
    }

    static String toColumn(String key) {
        if (key == null || key.isEmpty()) return key;
        if (key.contains("_")) return key.toUpperCase();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < key.length(); i++) {
            char c = key.charAt(i);
            char prev = i > 0 ? key.charAt(i - 1) : 0;
            // Insert underscore only when transitioning from lowercase to uppercase
            if (Character.isUpperCase(c) && Character.isLowerCase(prev)) {
                sb.append('_');
            }
            sb.append(Character.toUpperCase(c));
        }
        return sb.toString();
    }

    private Map<String, ColumnInfo> columnsOf(BcTable table) {
        return cache.computeIfAbsent(table.table(), t -> {
            List<Map<String, Object>> rows = jdbc.queryForList(
                    "SELECT COLUMN_NAME, DATA_TYPE, DATA_PRECISION, DATA_SCALE " +
                    "FROM ALL_TAB_COLUMNS WHERE OWNER='BCSYS' AND TABLE_NAME=?", t);
            Map<String, ColumnInfo> map = new LinkedHashMap<>();
            for (Map<String, Object> r : rows) {
                String name = (String) r.get("COLUMN_NAME");
                String type = (String) r.get("DATA_TYPE");
                Number precision = (Number) r.get("DATA_PRECISION");
                Number scale = (Number) r.get("DATA_SCALE");
                map.put(name, new ColumnInfo(type,
                        precision == null ? null : precision.intValue(),
                        scale == null ? null : scale.intValue()));
            }
            return map;
        });
    }

    private record ColumnInfo(String dataType, Integer precision, Integer scale) {}
}
