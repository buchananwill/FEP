package com.futuredyme.ServiceLayers.V3;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.jetbrains.annotations.NotNull;
import org.springframework.context.ApplicationContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

@Component
public class GenericDtoProcessor {

    private final ObjectMapper objectMapper;
    private final ApplicationContext applicationContext;


    public GenericDtoProcessor(ObjectMapper objectMapper, ApplicationContext applicationContext) {
        this.objectMapper = objectMapper;
        this.applicationContext = applicationContext;
    }


    public <D, S extends BaseDtoService<D>> D create(DtoProcessingContext<D, S> context, String jsonContent) {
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

    private <D, S extends BaseDtoService<D>> @NotNull S getService(DtoProcessingContext<D, S> context) {
        return applicationContext.getBean(context.getServiceClass());
    }

    public <D, S extends BaseDtoService<D>> D read(DtoProcessingContext<D, S> context, Long id) {
        return getService(context).getDtoById(id);
    }

    public List<Long> getIdList(DtoProcessingContext<?, ?> context) {
        return getService(context).getEntityIdList();
    }

    public List<?> getDtoList(DtoProcessingContext<?, ?> context) {
        return getService(context).getDtoList();
    }

    public List<?> getDtosFromIdList(DtoProcessingContext<?, ?> context, List<Long> id) {
        return getService(context).getDtosFromIdList(id);
    }

    public <D, S extends BaseDtoService<D>> List<D> getDtosFromExampleList(DtoProcessingContext<D, S> context, String exampleList) {
        List<D> deserializedJson = deserializeJson(exampleList, context.getListTypeReference());
        return getService(context).getDtosFromExampleList(deserializedJson);
    }

    public <D, S extends BaseDtoService<D>> Page<D> getDtoPage(DtoProcessingContext<D, S> context, Pageable pageable) {
        return getService(context).getDtoPage(pageable);
    }

    public <D, S extends BaseDtoService<D>> D updateEntity(DtoProcessingContext<D, S> context, Long id, String dto) {
        return getService(context).putEntity(id, deserializeJson(dto, context.getTypeReference()));
    }

    public Long deleteEntity(DtoProcessingContext<?, ?> context, Long id) {
        getService(context).deleteEntity(id);
        return id;
    }
}
