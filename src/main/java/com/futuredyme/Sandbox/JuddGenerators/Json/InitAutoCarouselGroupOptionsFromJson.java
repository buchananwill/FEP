package com.futuredyme.Sandbox.JuddGenerators.Json;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.futuredyme.Dto.AutoCarouselGroupOptionDto;
import com.futuredyme.Dto.WorkSchemaNodeManualDefinitionDto;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroupOption;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode.WorkSchemaNodeService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Component
public class InitAutoCarouselGroupOptionsFromJson extends AbstractInitFromJson<AutoCarouselGroupOptionDto, CarouselGroupOption>{


    private final ObjectMapper objectMapper;
    private final WorkSchemaNodeService workSchemaNodeService;


    public InitAutoCarouselGroupOptionsFromJson(@Qualifier("objectMapper") ObjectMapper objectMapper, WorkSchemaNodeService workSchemaNodeService) {
        super();
        this.objectMapper = objectMapper;
        this.workSchemaNodeService = workSchemaNodeService;
    }

    @Override
    protected void processJsonFile(InputStream jsonStream) throws IOException {
        TypeReference<List<AutoCarouselGroupOptionDto>> typeReference = new TypeReference<>() {};
        List<AutoCarouselGroupOptionDto> autoCarouselGroupOptions = objectMapper.readValue(jsonStream, typeReference);
        workSchemaNodeService.postAutoCarouselGroupOptions(autoCarouselGroupOptions);
    }
}
