package com.futuredyme.ServiceLayers.V2.ResourceFlowQueries;

import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowQuery;
import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowResponse;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.EntityViews.Party.IndividualClassificationsOnProviderRoleSuitability;
import com.futuredyme.EntityViews.ResourceRoleSuitability;
import com.futuredyme.ServiceLayers.Repositories.IndividualClassificationsOnProviderRoleSuitabilityRepository;
import com.futuredyme.EntityViews.Party.RelevantProviderRoleSuitability;
import com.futuredyme.ServiceLayers.Repositories.RelevantProviderRoleSuitabilityRepository;
import com.futuredyme.EntityViews.TaskAreaPerWorkTaskType;
import com.futuredyme.ServiceLayers.Repositories.TaskAreaPerWorkTaskTypeRepository;
import com.futuredyme.ServiceLayers.Repositories.PartyRepository;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ResourceFlowGraphService {

    private final RelevantProviderRoleSuitabilityRepository relevantProviderRoleSuitabilityRepository;
    private final IndividualClassificationsOnProviderRoleSuitabilityRepository individualClassificationsOnProviderRoleSuitabilityRepository;
    private final TaskAreaPerWorkTaskTypeRepository taskAreaPerWorkTaskTypeRepository;
    private final PartyRepository partyRepository;

    public ResourceFlowGraphService(RelevantProviderRoleSuitabilityRepository relevantProviderRoleSuitabilityRepository,
                                    IndividualClassificationsOnProviderRoleSuitabilityRepository individualClassificationsOnProviderRoleSuitabilityRepository,
                                    TaskAreaPerWorkTaskTypeRepository taskAreaPerWorkTaskTypeRepository, PartyRepository partyRepository) {
        this.relevantProviderRoleSuitabilityRepository = relevantProviderRoleSuitabilityRepository;
        this.individualClassificationsOnProviderRoleSuitabilityRepository = individualClassificationsOnProviderRoleSuitabilityRepository;
        this.taskAreaPerWorkTaskTypeRepository = taskAreaPerWorkTaskTypeRepository;
        this.partyRepository = partyRepository;
    }

    @Transactional
    public ResourceFlowResponse buildGraph(ResourceFlowQuery query) {

        return new ResourceFlowGraphBuilder<>(this::getResourceFlowInputData).getResourceFlowResponse(query);

    }

    private @NotNull ResourceFlowNodesData<ProviderRole> getResourceFlowInputData(ResourceFlowQuery query1) {
        Map<Integer, Integer> resourceFlowQuery = query1.workTaskTypeIndexToLoadMap();

//        List<IndividualClassificationsOnProviderRoleSuitability> resourceRequirementItems = individualClassificationsOnProviderRoleSuitabilityRepository.findByWorkTaskTypeIndexIn(query1.getWorkTaskTypeIndexSet());
//        List<Long> rriIdList = MappingFunctions.listToOtherList(resourceRequirementItems, IndividualClassificationsOnProviderRoleSuitability::getResourceRequirementItemId);

//        List<RelevantProviderRoleSuitability> byIdResourceRequirementItemIdIn = relevantProviderRoleSuitabilityRepository.findById_ResourceRequirementItemIdIn(rriIdList);

        // Disabling until the punch card system is fully re-designed.
        return new ResourceFlowNodesData<>(null, null
        //        byIdResourceRequirementItemIdIn, resourceRequirementItems
        );
    }


    @Transactional(readOnly = true)
    public ResourceFlowResponse flowTestFullPlan() {
        List<TaskAreaPerWorkTaskType> taskAreaList = taskAreaPerWorkTaskTypeRepository.findAll();
        ResourceFlowQuery resourceFlowQuery = getResourceFlowQuery(taskAreaList);
        return getResourceFlowWithAllProviderAvailabilities(resourceFlowQuery);

    }

    private static @NotNull ResourceFlowQuery getResourceFlowQuery(List<TaskAreaPerWorkTaskType> taskAreaList) {
        Map<Integer, Integer> items = taskAreaList.stream().collect(Collectors.toMap(
                        TaskAreaPerWorkTaskType::getWorkTaskTypeIndex,
                        taskArea -> (int) Math.round(taskArea.getTaskArea())
                )
        );
        return new ResourceFlowQuery(items);
    }

    @Transactional(readOnly = true)
    public ResourceFlowResponse getResourceFlowWithAllProviderAvailabilities(ResourceFlowQuery resourceFlowQuery) {
        ResourceFlowNodesData<ProviderRole> resourceFlowNodesData = getResourceFlowInputData(resourceFlowQuery);
        Set<Long> partyIdSet = resourceFlowNodesData.resourceRoleSuitabilities().stream().map(ResourceRoleSuitability::getBaseResourceId).collect(Collectors.toSet());
        List<Party> partyList = partyRepository.findAllById(partyIdSet);
        Map<Long, Party> longPartyMap = MappingFunctions.mapIdsToEntities(partyList);

        return new DynamicCapacityGraphBuilder<>(resourceFlowQuery, resourceFlowNodesData, longPartyMap).computeFlowTest();
    }


    @Transactional(readOnly = true)
    public ResourceFlowResponse flowTestWorkTaskTypeArea(List<TaskAreaPerWorkTaskType> taskAreaPerWorkTaskTypes) {
        ResourceFlowQuery resourceFlowQuery = getResourceFlowQuery(taskAreaPerWorkTaskTypes);
        return getResourceFlowWithAllProviderAvailabilities(resourceFlowQuery);
    }
}
