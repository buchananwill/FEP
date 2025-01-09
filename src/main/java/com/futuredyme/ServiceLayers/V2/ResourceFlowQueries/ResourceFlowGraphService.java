package com.futuredyme.ServiceLayers.V2.ResourceFlowQueries;

import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowQueryInterface;
import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowQueryMapRecord;
import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowResponse;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.EntityViews.Party.IndividualClassificationsOnProviderRoleSuitability;
import com.futuredyme.EntityViews.ResourceRoleSuitability;
import com.futuredyme.ServiceLayers.Repositories.IndividualClassificationsOnProviderRoleSuitabilityRepository;
import com.futuredyme.ServiceLayers.Repositories.RelevantProviderRoleSuitabilityRepository;
import com.futuredyme.EntityViews.TaskAreaPerWorkTaskType;
import com.futuredyme.ServiceLayers.Repositories.TaskAreaPerWorkTaskTypeRepository;
import com.futuredyme.ServiceLayers.Repositories.PartyRepository;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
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


        // Disabling until the punch card system is fully re-designed TODO: Re-implement.
    private @NotNull ResourceFlowNodesData getResourceFlowInputData(ResourceFlowQueryInterface query1) {
//        Map<Integer, Integer> resourceFlowQuery = query1.workTaskTypeIndexToLoadMap();

//        List<IndividualClassificationsOnProviderRoleSuitability> resourceRequirementItems = individualClassificationsOnProviderRoleSuitabilityRepository.findByWorkTaskTypeIndexIn(query1.getWorkTaskTypeIndexSet());
//        List<Long> rriIdList = MappingFunctions.listToOtherList(resourceRequirementItems, IndividualClassificationsOnProviderRoleSuitability::getResourceRequirementItemId);

//        List<RelevantProviderRoleSuitability> byIdResourceRequirementItemIdIn = relevantProviderRoleSuitabilityRepository.findById_ResourceRequirementItemIdIn(rriIdList);

        return new ResourceFlowNodesData(Collections.emptyList(), Collections.emptyList()
        //        byIdResourceRequirementItemIdIn, resourceRequirementItems
        );
    }


    private static @NotNull ResourceFlowQueryMapRecord getResourceFlowQuery(List<TaskAreaPerWorkTaskType> taskAreaList) {
        Map<Integer, Integer> items = taskAreaList.stream().collect(Collectors.toMap(
                        TaskAreaPerWorkTaskType::getWorkTaskTypeIndex,
                        taskArea -> (int) Math.round(taskArea.getTaskArea())
                )
        );
        return new ResourceFlowQueryMapRecord(items);
    }


    private ResourceFlowResponse testResourceFlowWithAllProviderAvailabilities(ResourceFlowQueryMapRecord resourceFlowQuery) {
        ResourceFlowNodesData resourceFlowNodesData = getResourceFlowInputData(resourceFlowQuery);
        Set<Long> partyIdSet = resourceFlowNodesData.resourceRoleSuitabilities().stream().map(ResourceRoleSuitability::getBaseResourceId).collect(Collectors.toSet());
        List<Party> partyList = partyRepository.findAllById(partyIdSet);
        Map<Long, Party> longPartyMap = MappingFunctions.mapIdsToEntities(partyList);

        return new DynamicCapacityGraphBuilder<>(resourceFlowQuery, resourceFlowNodesData, longPartyMap).computeFlowTest();
    }


    @Transactional(readOnly = true)
    public ResourceFlowResponse flowTestWorkTaskTypeArea(List<TaskAreaPerWorkTaskType> taskAreaPerWorkTaskTypes) {
        ResourceFlowQueryMapRecord resourceFlowQuery = getResourceFlowQuery(taskAreaPerWorkTaskTypes);
        return testResourceFlowWithAllProviderAvailabilities(resourceFlowQuery);
    }
}
