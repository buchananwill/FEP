package com.futuredyme.ServiceLayers.V2.Services.Tenancy.Init;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.futuredyme.Entities.Init.InitJsonTemplate;
import com.futuredyme.ServiceLayers.Security.SchemaContextHolder;
import com.futuredyme.ServiceLayers.V2.Services.Tenancy.TenancyService;
import org.springframework.context.ApplicationContext;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

@Component
public class InitDataProcessor {

    private final ObjectMapper objectMapper;
    private final ApplicationContext applicationContext;
    private final TenancyService tenancyService;


    public InitDataProcessor(ObjectMapper objectMapper, ApplicationContext applicationContext, TenancyService tenancyService) {
        this.objectMapper = objectMapper;
        this.applicationContext = applicationContext;
        this.tenancyService = tenancyService;
    }


    @Async
    public void process(List<InitJsonTemplate> templates) {

        for (InitJsonTemplate template : templates) {
            InitDataTypeEnum dataType = template.getDataTypeEnum();
            processTemplate(dataType.getContext(), template.getContent());
            tenancyService.setTenancyBaseline(SchemaContextHolder.getSchema(), template.getName());
        }
    }

    private <D, S> void processTemplate(DataProcessingContext<D, S> context, String jsonContent) {
        // Deserialize JSON into the expected type
        D deserializedData = deserializeJson(jsonContent, context.getTypeReference());

        // Retrieve the service
        S service = applicationContext.getBean(context.getServiceClass());

        // Invoke the service method with the deserialized data
        context.getServiceMethod().accept(service, deserializedData);
    }

    private <D> D deserializeJson(String jsonContent, TypeReference<D> typeReference) {
        try {
            return objectMapper.readValue(jsonContent, typeReference);
        } catch (IOException e) {
            throw new RuntimeException("Failed to deserialize JSON content", e);
        }
    }
}
