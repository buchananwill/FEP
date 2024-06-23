package com.futuredyme.LibrarySolvingIdeas.JGraphT.Graphs;

import com.futuredyme.Dto.Generic.Tertiary.ProviderRoleTypeWorkTaskTypeSuitabilityDto;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.LibrarySolvingIdeas.JGraphT.Nodes.GenericBiPartiteNode;
import com.futuredyme.Scheduling.DataAnalysis.ProviderRoleSuitabilityClassification;
import com.futuredyme.Scheduling.DataAnalysis.WorkTaskTypeBandwidthClassification;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.ProviderRoleTypeService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.Suitability.ProviderRoleSuitabilityService;
import org.jetbrains.annotations.NotNull;
import org.jgrapht.graph.DefaultWeightedEdge;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class WorkTaskTypeProviderBandwidthGraphBuilder {

    private final ProviderRoleSuitabilityService providerRoleSuitabilityService;

    private final ProviderRoleTypeService providerRoleTypeService;

    public WorkTaskTypeProviderBandwidthGraphBuilder(ProviderRoleSuitabilityService providerRoleSuitabilityService, ProviderRoleTypeService providerRoleTypeService) {
        this.providerRoleSuitabilityService = providerRoleSuitabilityService;
        this.providerRoleTypeService = providerRoleTypeService;
    }

    public BiPartiteGraph<WorkTaskTypeBandwidthClassification, ProviderRoleSuitabilityClassification, DefaultWeightedEdge> getSuitabilityBandwidthGraph(Long providerRoleTypeId) {
        BiPartiteGraph<WorkTaskTypeBandwidthClassification, ProviderRoleSuitabilityClassification, DefaultWeightedEdge> graph = new BiPartiteGraph<>(DefaultWeightedEdge.class);
        ProviderRoleType providerRoleType = providerRoleTypeService.getEntityById(providerRoleTypeId);

        ProviderRoleTypeWorkTaskTypeSuitabilityDto example = getExampleForQuery(providerRoleType);

        List<ProviderRoleTypeWorkTaskTypeSuitability> suitabilityList = providerRoleSuitabilityService.getEntitiesFromDtoExampleList(List.of(example)).stream()
                .filter(suitability -> suitability.getRating() > 0)
                .toList();

        Map<Party, List<ProviderRoleTypeWorkTaskTypeSuitability>> partyListMap = suitabilityList
                .stream()
                .collect(Collectors.groupingBy(ProviderRoleTypeWorkTaskTypeSuitability::getParty));

        Map<WorkTaskType, List<ProviderRoleTypeWorkTaskTypeSuitability>> workTaskTypeListMap = suitabilityList
                .stream()
                .collect(Collectors.groupingBy(ProviderRoleTypeWorkTaskTypeSuitability::getWorkTaskType));

        Map<WorkTaskType, Set<Party>> workTaskTypeSetMap = reMapListToSet(workTaskTypeListMap, ProviderRoleTypeWorkTaskTypeSuitability::getParty);
        Map<Party, Set<WorkTaskType>> partySetMap = reMapListToSet(partyListMap, ProviderRoleTypeWorkTaskTypeSuitability::getWorkTaskType);

        Map<Set<Party>, Set<WorkTaskType>> theKeysAreNotPartyClassificationsTheValuesAreWorkTaskTypeClassifications = compressComplementarySets(workTaskTypeSetMap);
        Map<Set<WorkTaskType>, Set<Party>> theKeysAreNotWorkTaskTypeClassificationsTheValueArePartyClassifications = compressComplementarySets(partySetMap);

        List<GenericBiPartiteNode<WorkTaskTypeBandwidthClassification, ProviderRoleSuitabilityClassification>> nodeAList = theKeysAreNotPartyClassificationsTheValuesAreWorkTaskTypeClassifications.entrySet().stream().map(entry -> new GenericBiPartiteNode<WorkTaskTypeBandwidthClassification, ProviderRoleSuitabilityClassification>(new WorkTaskTypeBandwidthClassification(entry.getValue(), entry.getKey(), providerRoleType), null)).toList();
        List<GenericBiPartiteNode<WorkTaskTypeBandwidthClassification, ProviderRoleSuitabilityClassification>> nodeBList = theKeysAreNotWorkTaskTypeClassificationsTheValueArePartyClassifications.entrySet().stream().map(entry -> new GenericBiPartiteNode<WorkTaskTypeBandwidthClassification, ProviderRoleSuitabilityClassification>(null, new ProviderRoleSuitabilityClassification(entry.getValue(), entry.getKey(), providerRoleType))).toList();

        nodeAList.forEach(graph::addVertex);
        nodeBList.forEach(graph::addVertex);

        for (GenericBiPartiteNode<WorkTaskTypeBandwidthClassification, ProviderRoleSuitabilityClassification> nodeA : nodeAList) {
            WorkTaskTypeBandwidthClassification typeAReference = nodeA.getTypeAReference();
            Set<Party> uSet = typeAReference.getUSet();
            for (GenericBiPartiteNode<WorkTaskTypeBandwidthClassification, ProviderRoleSuitabilityClassification> nodeB : nodeBList) {
                ProviderRoleSuitabilityClassification typeBReference = nodeB.getTypeBReference();
                Set<Party> tSet = typeBReference.getTSet();
                if (uSet.containsAll(tSet)) {
                    graph.addEdge(nodeA, nodeB);
                }
            }
        }

        return graph;
    }

    private static ProviderRoleTypeWorkTaskTypeSuitabilityDto getExampleForQuery(ProviderRoleType providerRoleType) {
        return new ProviderRoleTypeWorkTaskTypeSuitabilityDto.Builder()
                .providerRoleTypeId(providerRoleType.getId())
                .build();
    }

    private static <T, U, V> @NotNull Map<T, Set<V>> reMapListToSet(Map<T, List<U>> collect, Function<U, V> remapper) {
        return collect.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().stream().map(remapper::apply)
                                .collect(Collectors.toSet())
                ));
    }

    private static <T, U> Map<Set<U>, Set<T>> compressComplementarySets(Map<T, Set<U>> workTaskTypeSetMap) {
        Map<Set<U>, Set<T>> setUsetTMap = new HashMap<>();
        for (Map.Entry<T, Set<U>> workTaskTypeSetEntry : workTaskTypeSetMap.entrySet()) {
            setUsetTMap.computeIfAbsent(workTaskTypeSetEntry.getValue(), k -> new HashSet<>()).add(workTaskTypeSetEntry.getKey());
        }
        return setUsetTMap;
    }

}
