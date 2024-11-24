package com.futuredyme.ServiceLayers.V3;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.futuredyme.Dto.Generic.Graph.GraphDto;
import com.futuredyme.Dto.Generic.Graph.GraphDtoPutRequestBody;
import com.futuredyme.Dto.GenericNestedDto;
import com.futuredyme.Entities.Interfaces.Identifiable;
import com.futuredyme.ServiceLayers.V2.Interfaces.GraphService;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.springframework.context.ApplicationContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@Component
public class GenericDtoGraphProcessor extends AbstractGenericDtoProcessor {

    public GenericDtoGraphProcessor(ObjectMapper objectMapper, ApplicationContext applicationContext) {
        super(objectMapper, applicationContext);
    }
    

    private <Dto extends Identifiable<?>, GService extends GraphService<Dto>> @NotNull GService getService(DtoGraphProcessingContext<Dto, GService> context) {
        return applicationContext.getBean(context.getServiceClass());
    }
    
    
    public <Dto extends Identifiable<?>, GService extends GraphService<Dto>> GraphDto<Dto> getGraph(DtoGraphProcessingContext<Dto, GService> context) {
        GService service = getService(context);
        return service.getGraph();
    }

    
    public <Dto extends Identifiable<?>, GService extends GraphService<Dto>> GraphDto<Dto> putGraphDto(DtoGraphProcessingContext<Dto, GService> context, String graphDtoPutRequestBody) {
        GraphDtoPutRequestBody<Dto> deserializedBody = deserializeJson(graphDtoPutRequestBody, context.getGraphPutRequestTypeReference());
        GService service = getService(context);
        return service.putGraphDto(deserializedBody);
    }

    
    public <Dto extends Identifiable<?>, GService extends GraphService<Dto>> GraphDto<Dto> postNestedEntityTree(DtoGraphProcessingContext<Dto, GService> context, String nestedDtoString) {
        GenericNestedDto<Dto> genericNestedDto = deserializeJson(nestedDtoString, context.getNestedDtoTypeReference());
        GService service = getService(context);
        return service.postNestedEntityTree(genericNestedDto);
    }

    
    public <Dto extends Identifiable<?>, GService extends GraphService<Dto>> List<GraphDto<Dto>> postNestedEntityTreeList(DtoGraphProcessingContext<Dto, GService> context, String nestedDtoString) {
        List<GenericNestedDto<Dto>> genericNestedDtos = deserializeJson(nestedDtoString, context.getNestedDtoListTypeReference());
        GService service = getService(context);
        return service.postNestedEntityTreeList(genericNestedDtos);
    }

    public <Dto extends Identifiable<?>, GService extends GraphService<Dto>> List<GenericNestedDto<Dto>> getNestedEntityTreeList(DtoGraphProcessingContext<Dto, GService> context) {
        GService service = getService(context);
        return service.getNestedEntityTreeList();
    }

    public <Dto extends Identifiable<?>, GService extends GraphService<Dto>> List<Dto> getDtoListOfRootNodes(DtoGraphProcessingContext<Dto, GService> context) {
        GService service = getService(context);
        return service.getDtoListOfRootNodes();
    }

    public <Dto extends Identifiable<?>, GService extends GraphService<Dto>> GraphDto<Dto> getGraphByRootId(DtoGraphProcessingContext<Dto, GService> context, Long id) {
        GService service = getService(context);
        return service.getGraphByRootId(id);
    }

    public <Dto extends Identifiable<?>, GService extends GraphService<Dto>> GraphDto<Dto> getEntitiesWithDepthCondition(DtoGraphProcessingContext<Dto, GService> context, Long parentTypeId, @Nullable Integer depth, String depthOp) {
        GService service = getService(context);
        return service.getEntitiesWithDepthCondition(parentTypeId, depth, depthOp);
    }

    public <Dto extends Identifiable<?>, GService extends GraphService<Dto>> GraphDto<Dto> getGraph(DtoGraphProcessingContext<Dto, GService> context, List<Long> idList) {
        GService service = getService(context);
        return service.getGraph(idList);
    }
}
