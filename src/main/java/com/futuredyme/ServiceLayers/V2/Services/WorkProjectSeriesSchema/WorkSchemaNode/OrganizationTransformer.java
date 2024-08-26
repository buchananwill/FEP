package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode;

import com.futuredyme.Dto.DataSummaries.NestedWorkSchemaNodes.KnowledgeLevelSeriesGroup;
import com.futuredyme.Dto.Generic.Secondary.OrganizationDto;
import com.futuredyme.Dto.Generic.Tertiary.WorkSchemaNodeAssignmentDto;
import com.futuredyme.Dto.Generic.Types.OrganizationTypeDto;
import com.futuredyme.Entities.Party.Organization.OrganizationType;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.ServiceLayers.V2.Services.Party.Organization.OrganizationService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Organization.OrganizationTypeService;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class OrganizationTransformer implements BiConsumer<List<WorkSchemaNode>, KnowledgeLevelSeriesGroup> {

    private final OrganizationService organizationService;
    private final OrganizationTypeService organizationTypeService;

    public OrganizationTransformer(OrganizationService organizationService, OrganizationTypeService organizationTypeService) {
        this.organizationService = organizationService;
        this.organizationTypeService = organizationTypeService;
    }

    public void accept(List<WorkSchemaNode> workSchemaNodes, KnowledgeLevelSeriesGroup knowledgeLevelSeriesGroup) {
        OrganizationType orCreateEntity = organizationTypeService.getOrCreateEntity(new OrganizationTypeDto(0L, knowledgeLevelSeriesGroup.getOrganizationTypeName()));
        workSchemaNodes.stream()
                .filter(WorkSchemaNode::isUniqueRoot)
                .collect(Collectors.toMap(
                        Function.identity(),
                        node -> createNewOrg(node, orCreateEntity)
                ))
                .entrySet().stream()
                .toList();
    }

    private OrganizationDto createNewOrg(WorkSchemaNode node, OrganizationType orgType) {
        return organizationService.getOrCreateEntity(new OrganizationDto(
                0L,
                node.getOrGenerateName(),
                orgType.convertToDto(),
                new WorkSchemaNodeAssignmentDto(0L, 0L, node.getId())
        )).convertToDto();
    }
}
