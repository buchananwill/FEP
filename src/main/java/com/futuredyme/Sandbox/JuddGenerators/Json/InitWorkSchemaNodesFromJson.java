package com.futuredyme.Sandbox.JuddGenerators.Json;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.futuredyme.Dto.WorkSchemaNodeManualDefinitionDto;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.EntityViews.WorkSchemaNode.KnowledgeDomainsWithParentAndRgbDto;
import com.futuredyme.EntityViews.WorkSchemaNode.WorkSchemaNodeManualDefinition;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeDomainService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode.WorkSchemaNodeService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Component
public class InitWorkSchemaNodesFromJson extends AbstractInitFromJson<WorkSchemaNodeManualDefinitionDto, WorkSchemaNode>{


    private final ObjectMapper objectMapper;
    private final WorkSchemaNodeService workSchemaNodeService;


    public InitWorkSchemaNodesFromJson(@Qualifier("objectMapper") ObjectMapper objectMapper, WorkSchemaNodeService workSchemaNodeService) {
        super();
        this.objectMapper = objectMapper;
        this.workSchemaNodeService = workSchemaNodeService;
    }

    @Override
    protected void processJsonFile(InputStream jsonStream) throws IOException {
        TypeReference<List<WorkSchemaNodeManualDefinitionDto>> typeReference = new TypeReference<>() {};
        List<WorkSchemaNodeManualDefinitionDto> workSchemaNodeManualDefinitionDtos = objectMapper.readValue(jsonStream, typeReference);
        workSchemaNodeService.postManualDefinitions(workSchemaNodeManualDefinitionDtos);
    }
}
