package com.kyi.bc.notice.utils;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class JdbcResultMapper {
    private JdbcResultMapper() {
    }

    public static Map<String, Object> toCamelCase(Map<String, Object> source) {
        Map<String, Object> result = new LinkedHashMap<>();
        source.forEach((key, value) -> result.put(toCamelCase(key), mapValue(value)));
        return result;
    }

    private static Object mapValue(Object value) {
        if (value instanceof Map<?, ?> map) {
            Map<String, Object> typed = new LinkedHashMap<>();
            map.forEach((key, item) -> typed.put(String.valueOf(key), item));
            return toCamelCase(typed);
        }
        if (value instanceof List<?> list) {
            return list.stream().map(JdbcResultMapper::mapValue).toList();
        }
        return value;
    }

    private static String toCamelCase(String value) {
        StringBuilder result = new StringBuilder();
        boolean uppercase = false;
        for (char character : value.toLowerCase().toCharArray()) {
            if (character == '_') {
                uppercase = true;
            } else if (uppercase) {
                result.append(Character.toUpperCase(character));
                uppercase = false;
            } else {
                result.append(character);
            }
        }
        return result.toString();
    }
}
