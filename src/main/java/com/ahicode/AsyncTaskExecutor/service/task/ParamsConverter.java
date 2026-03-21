package com.ahicode.AsyncTaskExecutor.service.task;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class ParamsConverter {
    private final ObjectMapper objectMapper = new ObjectMapper();

    public Map<String, Object> toMap(Object params) {
        return objectMapper.convertValue(params, new TypeReference<Map<String, Object>>() {});
    }
}
