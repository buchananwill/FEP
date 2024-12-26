package com.futuredyme.ServiceLayers.Experimental.WorkPlanGenerator;

import com.futuredyme.Dto.Generic.Types.OrganizationTypeDto;
import com.futuredyme.Dto.WorkPlanRequest;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Party.Organization.OrganizationType;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNodeAssignment;
import com.futuredyme.ServiceLayers.Repositories.OrganizationRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkProjectSeriesSchemaRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkProjectSeriesSchemaUserToProviderRatio;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.V2.Services.Party.Organization.OrganizationTypeService;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.ExampleMatcher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class WorkPlanRequestOrganizationGenerator {
    private final WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository;
    private final OrganizationTypeService organizationTypeService;
    private final OrganizationRepository organizationRepository;

    public WorkPlanRequestOrganizationGenerator(WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository, OrganizationTypeService organizationTypeService, OrganizationRepository organizationRepository) {
        this.workProjectSeriesSchemaRepository = workProjectSeriesSchemaRepository;
        this.organizationTypeService = organizationTypeService;
        this.organizationRepository = organizationRepository;
    }

    /**
     * TODO Check through this logic again and re-write for readability and covering edge cases properly. (Consult expected graph types enum.)
     * */
    @Transactional
    public List<Long> generateWorkGroupOrganizations(
            WorkPlanRequest workPlanRequest,
            Long independentSchemaNodesRootId,
            Map<Long, SynchronizedWorkPlanRequest> rootNodeIdToRequestMap
    ) {
        String rootName = getOrganizationRootName(workPlanRequest);
        checkRootNodeName(rootName);
        String organizationTypeName = workPlanRequest.organizationTypeName();
        OrganizationType organizationType = organizationTypeService.getOrCreateEntity(new OrganizationTypeDto(null, organizationTypeName));
        Organization rootOrganization = null;

        Float lowestUserToProviderRatio = workProjectSeriesSchemaRepository.findDistinctByIdInOrderByUserToProviderRatioAsc(workPlanRequest.independentWorkSchemas()).findFirst().map(WorkProjectSeriesSchemaUserToProviderRatio::getUserToProviderRatio).orElse(1F);
        int independentWorkGroupsNeeded = (int) Math.round(Math.ceil((float) workPlanRequest.numberOfUsers() / lowestUserToProviderRatio));

        List<Organization> leafOrganizations = new ArrayList<>(generateOrganizations(independentWorkGroupsNeeded, organizationTypeName, workPlanRequest.planName()));
        List<Organization> allOrganizations = new ArrayList<>(leafOrganizations);

        Map<Long, List<Organization>> intermediateOrganizations = rootNodeIdToRequestMap.entrySet()
                .stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        parallelWorkPlanRequest -> generateOrganizations(parallelWorkPlanRequest.getValue().organizationRepeatCount(), organizationTypeName, parallelWorkPlanRequest.getValue().name()))
                );

        intermediateOrganizations.values().forEach(allOrganizations::addAll);

        List<Organization> rootList = intermediateOrganizations.values().stream().filter(list -> list.size() == 1).findFirst().orElse(new ArrayList<>());
        if (rootList.isEmpty()) {
            rootOrganization = new Organization(rootName);
            allOrganizations.add(rootOrganization);
        } else {
            if (rootList.size() > 1) {
                throw new IllegalStateException("Multiple root nodes created from request.");
            }
            rootOrganization = rootList.get(0);
            rootOrganization.setName(rootName);
        }
        allOrganizations.forEach(org -> org.setType(organizationType));
        organizationRepository.saveAllAndFlush(allOrganizations);

        WorkPlanGraphType graphType = getGraphType(allOrganizations.size(), intermediateOrganizations.values().stream().mapToInt(Collection::size).sum());
        // Desired outcome:
        // 1. Single unique root, regardless of how many leaves,
        // 2. If there are no intermediate organizations, attach the leaves directly to the root.
        // 3. If there are any intermediate organizations, attach the leaves to the intermediate organizations.

        for (int i = 0; i < leafOrganizations.size(); i++) {
            Organization leaf = leafOrganizations.get(i);
            if (graphType.equals(WorkPlanGraphType.TWO_GENERATIONS)) {
                leaf.getClosureManager().attachToParent(rootOrganization);
            } else {
            for (List<Organization> intermediateOrganizationSublist : intermediateOrganizations.values()) {
                if (intermediateOrganizationSublist.size() == 1) continue;
                // TODO Fix this distribution: it needs to minimize mixing of lines of inheritance. May have to pre-compute how many leaves per intermediary, then "fill a bucket and move on"?
                Organization intermediateOrganization = intermediateOrganizationSublist.get(i % intermediateOrganizationSublist.size());
                leaf.getClosureManager().attachToParent(intermediateOrganization);
            }
            }
            new WorkSchemaNodeAssignment(leaf, independentSchemaNodesRootId);
        }
        for (Map.Entry<Long, List<Organization>> entry : intermediateOrganizations.entrySet()) {
            Long workSchemaNodeId = entry.getKey();
            List<Organization> intermediateOrganizationSubList = entry.getValue();
            for (Organization organization : intermediateOrganizationSubList) {
                new WorkSchemaNodeAssignment(organization, workSchemaNodeId);
                if (organization.equals(rootOrganization)) continue;
                organization.getClosureManager().attachToParent(rootOrganization);
            }
        }

        return MappingFunctions.getIds(allOrganizations);
    }

    private WorkPlanGraphType getGraphType(int allNodes, int nonLeafNodes) {
        if (allNodes < 1) throw new IllegalArgumentException("Cannot create empty Work Plan graph");
        if (allNodes == 1) return WorkPlanGraphType.SINGLE_NODE;
        if (nonLeafNodes == 1) return WorkPlanGraphType.TWO_GENERATIONS;
        else return WorkPlanGraphType.THREE_GENERATIONS;
    }

    private void checkRootNodeName(String rootName) {
        ExampleMatcher withName = ExampleMatcher.matching()
                .withMatcher("name", ExampleMatcher.GenericPropertyMatchers.exact())
                .withIgnoreNullValues();
        if (organizationRepository.exists(Example.of(new Organization(rootName), withName))) {
            throw new IllegalArgumentException("Root node with this name already exists");
        };
    }

    public void checkRootNodeName(WorkPlanRequest workPlanRequest) {
        checkRootNodeName(getOrganizationRootName(workPlanRequest));
    }

    private static @NotNull String getOrganizationRootName(WorkPlanRequest workPlanRequest) {
        return String.format("%s - Root", workPlanRequest.planName());
    }

    private static List<Organization> generateOrganizations(int organizationsNeeded, String organizationTypeName, String prefix) {
        List<Organization> organizations = new ArrayList<>();
        for (int i = 0; i < organizationsNeeded; i++) {
            Organization organization = new Organization(String.format("%s - %s %d", prefix, organizationTypeName, i));
            organizations.add(organization);
        }
        return organizations;
    }
}
