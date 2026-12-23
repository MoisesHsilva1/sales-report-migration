package com.example.sales.report;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

@Component
@RequiredArgsConstructor
public class Util {

    @Autowired
    private final ObjectMapper objectMapper;

    public <T> T parseJsonToType(final String json, final Class<T> tClass) {
        if (!StringUtils.hasText(json) || ObjectUtils.isEmpty(tClass)) {
            return null;
        }

        try {
            return objectMapper.readValue(removeUtf8Bom(json), tClass);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Invalid JSON", e);
        }
    }

    private String removeUtf8Bom(String value) {
        if (value.startsWith("\uFEFF")) {
            return value.substring(1);
        }

        return value;
    }

}
