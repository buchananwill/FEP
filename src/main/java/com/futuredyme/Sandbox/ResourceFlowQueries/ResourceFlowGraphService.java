package com.futuredyme.Sandbox.ResourceFlowQueries;

import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowQuery;
import com.futuredyme.Dto.ResourceFlowQueries.ResourceFlowResponse;
import com.futuredyme.EntityViews.Party.*;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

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
        Map<Long, Integer> resourceFlowQuery = query.items();

        List<IndividualClassificationsOnProviderRoleSuitability> resourceRequirementItems = individualClassificationsOnProviderRoleSuitabilityRepository.findByWorkTaskTypeIdIn(resourceFlowQuery.keySet());
        List<Long> rriIdList = MappingFunctions.listToOtherList(resourceRequirementItems, IndividualClassificationsOnProviderRoleSuitability::getResourceRequirementItemId);

        List<RelevantProviderRoleSuitability> byIdResourceRequirementItemIdIn = relevantProviderRoleSuitabilityRepository.findById_ResourceRequirementItemIdIn(rriIdList);

        return ResourceFlowGraphBuilder.getResourceFlowResponse(byIdResourceRequirementItemIdIn, resourceRequirementItems, resourceFlowQuery);

    }



}
