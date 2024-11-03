package com.futuredyme.Sandbox.SchoolGenerators.Json;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.EntityViews.WorkSchemaNode.KnowledgeDomainsWithParentAndRgbDto;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeDomainService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Component
public class InitKnowledgeDomainsFromJson extends AbstractInitFromJson<KnowledgeDomainsWithParentAndRgbDto, KnowledgeDomain>{


    private final ObjectMapper objectMapper;
    private final KnowledgeDomainService knowledgeDomainService;

    public InitKnowledgeDomainsFromJson(@Qualifier("objectMapper") ObjectMapper objectMapper, KnowledgeDomainService knowledgeDomainService) {
        super();
        this.objectMapper = objectMapper;
        this.knowledgeDomainService = knowledgeDomainService;
    }

    @Override
    protected void processJsonFile(InputStream jsonStream) throws IOException {
        TypeReference<List<KnowledgeDomainsWithParentAndRgbDto>> typeReference = new TypeReference<>() {};
        List<KnowledgeDomainsWithParentAndRgbDto> knowledgeDomainsWithParentAndRgbDtos = objectMapper.readValue(jsonStream, typeReference);
        knowledgeDomainService.postWithKnowledgeDomainWithParentAndRgbDto(knowledgeDomainsWithParentAndRgbDtos);
    }
}
