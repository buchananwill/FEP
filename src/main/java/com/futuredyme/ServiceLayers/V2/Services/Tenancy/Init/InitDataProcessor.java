package com.futuredyme.ServiceLayers.V2.Services.Tenancy.Init;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.futuredyme.Dto.InitJsonTemplateDto;
import com.futuredyme.ServiceLayers.V2.Services.Tenancy.TenancyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;
import java.util.function.Consumer;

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

    public void process(List<InitJsonTemplateDto> templates, Consumer<Long> onSuccessConsumeEachTemplateId) {
        try {
            for (InitJsonTemplateDto template : templates) {
                InitDataTypeEnum dataType = InitDataTypeEnum.fromName(template.dataType().name());;
                boolean processed = processTemplate(dataType.getContext(), template.content());
                if (processed) {
                    log.info("Processed template: {}", template.name());
                    onSuccessConsumeEachTemplateId.accept(template.id());
                }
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
