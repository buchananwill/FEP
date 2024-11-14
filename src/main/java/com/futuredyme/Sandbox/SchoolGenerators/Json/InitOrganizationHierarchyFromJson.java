package com.futuredyme.Sandbox.SchoolGenerators.Json;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.futuredyme.Dto.OrganizationWorkHierarchyDto;
import com.futuredyme.Dto.WorkSchemaNodeManualDefinitionDto;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.ServiceLayers.V2.Services.Party.Organization.OrganizationService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Component
public class InitOrganizationHierarchyFromJson extends AbstractInitFromJson<OrganizationWorkHierarchyDto, Organization>{


    private final ObjectMapper objectMapper;
    private final OrganizationService organizationService;


    public InitOrganizationHierarchyFromJson(@Qualifier("objectMapper") ObjectMapper objectMapper, OrganizationService organizationService) {
        super();
        this.objectMapper = objectMapper;
        this.organizationService = organizationService;
    }

    @Override
    protected void processJsonFile(InputStream jsonStream) throws IOException {
        TypeReference<List<OrganizationWorkHierarchyDto>> typeReference = new TypeReference<>() {};
        List<OrganizationWorkHierarchyDto> organizationWorkHierarchyDtos = objectMapper.readValue(jsonStream, typeReference);
        organizationService.postOrganizationWorkHierarchy(organizationWorkHierarchyDtos);
    }
}
