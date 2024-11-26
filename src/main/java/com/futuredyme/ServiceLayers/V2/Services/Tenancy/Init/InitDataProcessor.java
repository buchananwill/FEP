package com.futuredyme.ServiceLayers.V2.Services.Tenancy.Init;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.futuredyme.Entities.Init.InitJsonTemplate;
import com.futuredyme.ServiceLayers.Security.SchemaContextHolder;
import com.futuredyme.ServiceLayers.V2.Services.Tenancy.TenancyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

@Component
public class InitDataProcessor {

    private static final Logger log = LoggerFactory.getLogger(InitDataProcessor.class);
    private final ObjectMapper objectMapper;
    private final ApplicationContext applicationContext;
    private final TenancyService tenancyService;


    public InitDataProcessor(ObjectMapper objectMapper, ApplicationContext applicationContext, TenancyService tenancyService) {
        this.objectMapper = objectMapper;
        this.applicationContext = applicationContext;
        this.tenancyService = tenancyService;
    }


//    @Async
    public void process(List<InitJsonTemplate> templates) {

        try {
            for (InitJsonTemplate template : templates) {
                InitDataTypeEnum dataType = template.getDataTypeEnum();
                boolean processed = processTemplate(dataType.getContext(), template.getContent());
                if (processed) {
                    log.info("Processed template: {}", template.getName());
                }
                tenancyService.setTenancyBaseline(SchemaContextHolder.getSchema(), template.getName());
            }
        } catch (Exception e) {
            log.error(e.getMessage());
            throw new RuntimeException(e);
        }
    }

    private <D, S> boolean processTemplate(DataProcessingContext<D, S> context, String jsonContent) {
        // Deserialize JSON into the expected type
        D deserializedData = deserializeJson(jsonContent, context.getTypeReference());

        // Retrieve the service
        S service = applicationContext.getBean(context.getServiceClass());

        try {
            // Invoke the service method with the deserialized data
            context.getServiceMethod().accept(service, deserializedData);
            return true;
        } catch (Exception e) {
            log.error(e.getMessage());
            throw new RuntimeException(e);
        }
    }

    private <D> D deserializeJson(String jsonContent, TypeReference<D> typeReference) {
        try {
            return objectMapper.readValue(jsonContent, typeReference);
        } catch (IOException e) {
            throw new RuntimeException("Failed to deserialize JSON content", e);
        }
    }
}
