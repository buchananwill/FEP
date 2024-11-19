package com.futuredyme.ServiceLayers.V3;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.jetbrains.annotations.NotNull;
import org.springframework.context.ApplicationContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Component
public class GenericDtoProcessor {

    private final ObjectMapper objectMapper;
    private final ApplicationContext applicationContext;


    public GenericDtoProcessor(ObjectMapper objectMapper, ApplicationContext applicationContext) {
        this.objectMapper = objectMapper;
        this.applicationContext = applicationContext;
    }


    public <D, S extends BaseDtoService<D>, BS extends BaseDtoBatchService<D>> D create(DtoProcessingContext<D, S, BS> context, String jsonContent) {
        // Deserialize JSON into the expected type
        D deserializedData = deserializeJson(jsonContent, context.getTypeReference());

        // Retrieve the service
        S service = getService(context);

        // Invoke the service method with the deserialized data
        return service.createEntity(deserializedData);
    }

    private <D> D deserializeJson(String jsonContent, TypeReference<D> typeReference) {
        try {
            return objectMapper.readValue(jsonContent, typeReference);
        } catch (IOException e) {
            throw new RuntimeException("Failed to deserialize JSON content", e);
        }
    }

    private <D, S extends BaseDtoService<D>, BS extends BaseDtoBatchService<D>> @NotNull S getService(DtoProcessingContext<D, S, BS> context) {
        return applicationContext.getBean(context.getServiceClass());
    }

    public <D, S extends BaseDtoService<D>, BS extends BaseDtoBatchService<D>> D read(DtoProcessingContext<D, S, BS> context, Long id) {
        return getService(context).getDtoById(id);
    }

    public List<Long> getIdList(DtoProcessingContext<?, ?, ?> context) {
        return getService(context).getEntityIdList();
    }

    public List<?> getDtoList(DtoProcessingContext<?, ?, ?> context) {
        return getService(context).getDtoList();
    }

    public List<?> getDtosFromIdList(DtoProcessingContext<?, ?, ?> context, List<Long> id) {
        return getService(context).getDtosFromIdList(id);
    }

    public <D, S extends BaseDtoService<D>, BS extends BaseDtoBatchService<D>> List<D> getDtosFromExampleList(DtoProcessingContext<D, S, BS> context, String exampleList) {
        List<D> deserializedJson = deserializeJson(exampleList, context.getListTypeReference());
        return getService(context).getDtosFromExampleList(deserializedJson);
    }

    public <D, S extends BaseDtoService<D>, BS extends BaseDtoBatchService<D>> Page<D> getDtoPage(DtoProcessingContext<D, S, BS> context, Pageable pageable) {
        return getService(context).getDtoPage(pageable);
    }

    public <D, S extends BaseDtoService<D>, BS extends BaseDtoBatchService<D>> D updateEntity(DtoProcessingContext<D, S, BS> context, Long id, String dto) {
        return getService(context).putEntity(id, deserializeJson(dto, context.getTypeReference()));
    }

    public Long deleteEntity(DtoProcessingContext<?, ?, ?> context, Long id) {
        getService(context).deleteEntity(id);
        return id;
    }

    public <D, S extends BaseDtoService<D>, BS extends BaseDtoBatchService<D>> List<?> createEntities(DtoProcessingContext<D, S, BS> context, String dtoList) {
        return getBatchService(context).createSaveAndFlushEntitiesFromDtoList(deserializeJson(dtoList, context.getListTypeReference()));
    }

    private <BS extends BaseDtoBatchService<D>, D, S extends BaseDtoService<D>> BS getBatchService(DtoProcessingContext<D, S, BS> context) {
        return Optional.ofNullable(context.getBatchServiceClass())
                .map(applicationContext::getBean)
                .orElseThrow(() -> new IllegalArgumentException(String.format("Batch operations not supported for %s", context.getTypeReference().getType())));

    }

    public <D, S extends BaseDtoService<D>, BS extends BaseDtoBatchService<D>> List<D> updateEntities(DtoProcessingContext<D, S, BS> context, String dtoList) {
        return getBatchService(context).updateEntitiesFromDtoListAndSave(deserializeJson(dtoList, context.getListTypeReference()));
    }

    public <D, S extends BaseDtoService<D>, BS extends BaseDtoBatchService<D>> void deleteEntitiesFromIdList(DtoProcessingContext<D, S, BS> context, List<Long> idList) {
        getBatchService(context).deleteEntitiesFromIdList(idList);
    }
}
