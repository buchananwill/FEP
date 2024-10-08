package com.futuredyme.Sandbox.ResourceFlowQueries;

import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowQuery;
import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowResponse;
import com.futuredyme.EntityViews.Party.IndividualClassificationsOnProviderRoleSuitability;
import com.futuredyme.EntityViews.Party.IndividualClassificationsOnProviderRoleSuitabilityRepository;
import com.futuredyme.EntityViews.Party.RelevantProviderRoleSuitability;
import com.futuredyme.EntityViews.Party.RelevantProviderRoleSuitabilityRepository;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
public class ResourceFlowGraphService {

    private final RelevantProviderRoleSuitabilityRepository relevantProviderRoleSuitabilityRepository;
    private final IndividualClassificationsOnProviderRoleSuitabilityRepository individualClassificationsOnProviderRoleSuitabilityRepository;

    public ResourceFlowGraphService(RelevantProviderRoleSuitabilityRepository relevantProviderRoleSuitabilityRepository,
                                    IndividualClassificationsOnProviderRoleSuitabilityRepository individualClassificationsOnProviderRoleSuitabilityRepository) {
        this.relevantProviderRoleSuitabilityRepository = relevantProviderRoleSuitabilityRepository;
        this.individualClassificationsOnProviderRoleSuitabilityRepository = individualClassificationsOnProviderRoleSuitabilityRepository;
    }

    @Transactional
    public ResourceFlowResponse buildGraph(ResourceFlowQuery query) {

        return new ResourceFlowGraphBuilder(this::getResourceFlowInputData).getResourceFlowResponse(query);

    }

    private @NotNull ResourceFlowInputData getResourceFlowInputData(ResourceFlowQuery query1) {
        Map<Long, Integer> resourceFlowQuery = query1.items();

        List<IndividualClassificationsOnProviderRoleSuitability> resourceRequirementItems = individualClassificationsOnProviderRoleSuitabilityRepository.findByWorkTaskTypeIdIn(resourceFlowQuery.keySet());
        List<Long> rriIdList = MappingFunctions.listToOtherList(resourceRequirementItems, IndividualClassificationsOnProviderRoleSuitability::getResourceRequirementItemId);

        List<RelevantProviderRoleSuitability> byIdResourceRequirementItemIdIn = relevantProviderRoleSuitabilityRepository.findById_ResourceRequirementItemIdIn(rriIdList);
        return new ResourceFlowInputData(byIdResourceRequirementItemIdIn, resourceRequirementItems);
    }


}
