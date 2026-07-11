package com.platform.common.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * JSON工具类
 */
public final class JsonUtils {

    private static final ObjectMapper OBJECT_MAPPER =
            new ObjectMapper();

    private JsonUtils() {
    }

    /**
     * 对象转JSON
     */
    public static String toJson(Object object) {

        try {

            return OBJECT_MAPPER.writeValueAsString(object);

        } catch (JsonProcessingException e) {

            throw new RuntimeException("JSON serialize error", e);

        }

    }

    /**
     * JSON转对象
     */
    public static <T> T parse(String json,
                              Class<T> clazz) {

        try {

            return OBJECT_MAPPER.readValue(json, clazz);

        } catch (Exception e) {

            throw new RuntimeException("JSON parse error", e);

        }

    }

}