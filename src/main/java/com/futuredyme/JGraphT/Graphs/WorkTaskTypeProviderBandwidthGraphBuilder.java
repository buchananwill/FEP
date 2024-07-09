package com.futuredyme.JGraphT.Graphs;

import com.futuredyme.Dto.Generic.Tertiary.ProviderRoleTypeWorkTaskTypeSuitabilityDto;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.JGraphT.Nodes.GenericBiPartiteNode;
import com.futuredyme.Scheduling.DataAnalysis.ProviderRoleSuitabilityClassification;
import com.futuredyme.Scheduling.DataAnalysis.WorkTaskTypeBandwidthClassification;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.ProviderRoleTypeService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.Suitability.ProviderRoleSuitabilityService;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.BiFunction;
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

    public WorkTaskTypeClassificationGraph getSuitabilityBandwidthGraph(Long providerRoleTypeId) {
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

        List<WorkTaskTypeBandwidthClassification> classificationAList = getList(theKeysAreNotPartyClassificationsTheValuesAreWorkTaskTypeClassifications, (setU, setT) -> new WorkTaskTypeBandwidthClassification(setT, setU, providerRoleType));
        List<ProviderRoleSuitabilityClassification> classificationBList = getList(theKeysAreNotWorkTaskTypeClassificationsTheValueArePartyClassifications, ((workTaskTypes, partySet) -> new ProviderRoleSuitabilityClassification(partySet, workTaskTypes, providerRoleType)));
        List<GenericBiPartiteNode<WorkTaskTypeBandwidthClassification, ProviderRoleSuitabilityClassification>> nodeAList = classificationAList.stream().map(classification -> new GenericBiPartiteNode<WorkTaskTypeBandwidthClassification, ProviderRoleSuitabilityClassification>(classification, null)).toList();
        List<GenericBiPartiteNode<WorkTaskTypeBandwidthClassification, ProviderRoleSuitabilityClassification>> nodeBList = classificationBList.stream().map(classification -> new GenericBiPartiteNode<WorkTaskTypeBandwidthClassification, ProviderRoleSuitabilityClassification>(null, classification)).toList();

        return createSuitabilityBandwidthGraph(nodeAList, nodeBList);
    }

    private static <T, U, V> @NotNull List<V> getList(Map<Set<U>, Set<T>> theValuesAreClassifications, BiFunction<Set<U>, Set<T>, V> setSetVBiFunction) {
        return theValuesAreClassifications.entrySet().stream().map(entry -> setSetVBiFunction.apply(entry.getKey(), entry.getValue())).toList();
    }

    public static @NotNull WorkTaskTypeClassificationGraph createSuitabilityBandwidthGraph(List<GenericBiPartiteNode<WorkTaskTypeBandwidthClassification, ProviderRoleSuitabilityClassification>> nodeAList, List<GenericBiPartiteNode<WorkTaskTypeBandwidthClassification, ProviderRoleSuitabilityClassification>> nodeBList) {
        WorkTaskTypeClassificationGraph graph = new WorkTaskTypeClassificationGraph();
        nodeAList.forEach(graph::addVertex);
        nodeBList.forEach(graph::addVertex);

        for (GenericBiPartiteNode<WorkTaskTypeBandwidthClassification, ProviderRoleSuitabilityClassification> nodeA : nodeAList) {
            WorkTaskTypeBandwidthClassification typeAReference = nodeA.getTypeAReference();
            Set<Party> uSet = typeAReference.getSetOfU();
            for (GenericBiPartiteNode<WorkTaskTypeBandwidthClassification, ProviderRoleSuitabilityClassification> nodeB : nodeBList) {
                ProviderRoleSuitabilityClassification typeBReference = nodeB.getTypeBReference();
                Set<Party> tSet = typeBReference.getSetOfT();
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
