package com.futuredyme.ServiceLayers.Experimental.WorkPlanGenerator;

import com.futuredyme.Dto.Generic.Types.OrganizationTypeDto;
import com.futuredyme.Dto.WorkPlanRequest;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Party.Organization.OrganizationType;
import com.futuredyme.ServiceLayers.Repositories.OrganizationRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkProjectSeriesSchemaRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkProjectSeriesSchemaUserToProviderRatio;
import com.futuredyme.ServiceLayers.V2.Services.Party.Organization.OrganizationTypeService;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.ExampleMatcher;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Step 1: Generates all required organization nodes based on the work plan request
 */
@Component
public class OrganizationNodeGenerator {
    private final WorkProjectSeriesSchemaRepository schemaRepository;
    private final OrganizationTypeService organizationTypeService;
    private final OrganizationRepository organizationRepository;

    public OrganizationNodeGenerator(
            WorkProjectSeriesSchemaRepository schemaRepository,
            OrganizationTypeService organizationTypeService,
            OrganizationRepository organizationRepository) {
        this.schemaRepository = schemaRepository;
        this.organizationTypeService = organizationTypeService;
        this.organizationRepository = organizationRepository;
    }

    public OrganizationNodes generateNodes(
            WorkPlanRequest workPlanRequest,
            Map<Long, SynchronizedWorkPlanRequest> rootNodeIdToRequestMap) {

        // Validate and create organization type
        String organizationTypeName = workPlanRequest.organizationTypeName();
        OrganizationType orgType = organizationTypeService.getOrCreateEntity(
                new OrganizationTypeDto(null, organizationTypeName)
        );

        // Calculate required leaf nodes
        int leafCount = calculateRequiredLeafCount(workPlanRequest);
        List<Organization> leafNodes = createOrganizations(
                leafCount,
                organizationTypeName,
                workPlanRequest.planName()
        );

        // Generate intermediate nodes for each schema
        Map<Long, List<Organization>> intermediateNodes = rootNodeIdToRequestMap.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> createOrganizations(
                                entry.getValue().organizationRepeatCount(),
                                organizationTypeName,
                                entry.getValue().name()
                        )
                ));

        // Create root node
        String rootName = getRootName(workPlanRequest);
        validateRootName(rootName);
        Organization rootNode = new Organization(rootName);

        // Set type for all organizations
        OrganizationNodes nodes = new OrganizationNodes(leafNodes, intermediateNodes, rootNode);
        nodes.getAllOrganizations().forEach(org -> org.setType(orgType));

        // Save all nodes
        organizationRepository.saveAllAndFlush(nodes.getAllOrganizations());

        return nodes;
    }

    private static @NotNull String getRootName(WorkPlanRequest workPlanRequest) {
        return String.format("%s - Root", workPlanRequest.planName());
    }

    private int calculateRequiredLeafCount(WorkPlanRequest workPlanRequest) {
        Float lowestRatio = schemaRepository
                .findDistinctByIdInOrderByUserToProviderRatioAsc(workPlanRequest.independentWorkSchemas())
                .findFirst()
                .map(WorkProjectSeriesSchemaUserToProviderRatio::getUserToProviderRatio)
                .orElse(1F);

        return (int) Math.round(Math.ceil((float) workPlanRequest.numberOfUsers() / lowestRatio));
    }

    private void validateRootName(String rootName) {
        ExampleMatcher matcher = ExampleMatcher.matching()
                .withMatcher("name", ExampleMatcher.GenericPropertyMatchers.exact())
                .withIgnoreNullValues();
        if (organizationRepository.exists(Example.of(new Organization(rootName), matcher))) {
            throw new IllegalArgumentException("Root node with this name already exists");
        }
    }



    private List<Organization> createOrganizations(int count, String typeName, String prefix) {
        return IntStream.range(0, count)
                .mapToObj(i -> new Organization(String.format("%s - %s %d", prefix, typeName, i)))
                .collect(Collectors.toList());
    }

    public void checkRootNodeName(WorkPlanRequest workPlanRequest) {
        validateRootName(getRootName(workPlanRequest));
    }
}
