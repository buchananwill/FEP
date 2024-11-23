package com.futuredyme.ServiceLayers.V3;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.ApplicationContext;

import java.io.IOException;

public class AbstractGenericDtoProcessor {
    protected final ObjectMapper objectMapper;
    protected final ApplicationContext applicationContext;

    public AbstractGenericDtoProcessor(ObjectMapper objectMapper, ApplicationContext applicationContext) {
        this.objectMapper = objectMapper;
        this.applicationContext = applicationContext;
    }

    protected <D> D deserializeJson(String jsonContent, TypeReference<D> typeReference) {
        try {
            return objectMapper.readValue(jsonContent, typeReference);
        } catch (IOException e) {
            throw new RuntimeException("Failed to deserialize JSON content", e);
        }
    }
}
