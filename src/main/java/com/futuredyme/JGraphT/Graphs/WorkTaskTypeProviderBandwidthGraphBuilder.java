package com.futuredyme.JGraphT.Graphs;

import com.futuredyme.Dto.Generic.Tertiary.ProviderRoleTypeWorkTaskTypeSuitabilityDto;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Scheduling.Work.Type.ResourceRequirementItem;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeResourceRequirement;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeResourceRequirementRepository;
import com.futuredyme.JGraphT.Nodes.GenericBiPartiteNode;
import com.futuredyme.Scheduling.DataAnalysis.BandwidthClassification;
import com.futuredyme.Scheduling.DataAnalysis.ProviderRoleSuitabilityClassification;
import com.futuredyme.Scheduling.DataAnalysis.WorkTaskTypeBandwidthClassification;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.ProviderRoleTypeService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.Suitability.ProviderRoleSuitabilityService;
import org.jetbrains.annotations.NotNull;
import org.jgrapht.graph.DefaultWeightedEdge;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

@Component
public class WorkTaskTypeProviderBandwidthGraphBuilder {

    private final ProviderRoleSuitabilityService providerRoleSuitabilityService;

    private final WorkTaskTypeResourceRequirementRepository workTaskTypeResourceRequirementRepository;

    public WorkTaskTypeProviderBandwidthGraphBuilder(ProviderRoleSuitabilityService providerRoleSuitabilityService, ProviderRoleTypeService providerRoleTypeService,
                                                     WorkTaskTypeResourceRequirementRepository workTaskTypeResourceRequirementRepository) {
        this.providerRoleSuitabilityService = providerRoleSuitabilityService;
        this.workTaskTypeResourceRequirementRepository = workTaskTypeResourceRequirementRepository;
    }

    public @NotNull BandwidthClassificationGraph<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>, DefaultWeightedEdge> getSuitabilityBandwidthGraph() {

        List<WorkTaskTypeResourceRequirement> workTaskTypeResourceRequirements = workTaskTypeResourceRequirementRepository.findAll();
        List<ProviderRoleTypeWorkTaskTypeSuitabilityDto> list = workTaskTypeResourceRequirements.stream()
                .map(WorkTaskTypeResourceRequirement::getResourceRequirementItems)
                .flatMap(List::stream)
                .map(ResourceRequirementItem::getProviderRoleType)
                .filter(Objects::nonNull)
                .map(WorkTaskTypeProviderBandwidthGraphBuilder::getExampleForQuery)
                .toList();


        List<ProviderRoleTypeWorkTaskTypeSuitability> suitabilityList = providerRoleSuitabilityService.getEntitiesFromDtoExampleList(list).stream()
                .filter(suitability -> suitability.getRating() > 0)
                .toList();

        Map<WorkTaskType, List<ProviderRoleTypeWorkTaskTypeSuitability>> workTaskTypeListMap = suitabilityList
                .stream()
                .collect(Collectors.groupingBy(ProviderRoleTypeWorkTaskTypeSuitability::getWorkTaskType));

        Map<Party, Map<WorkTaskType, Set<ResourceRequirementItem>>> partyForThisWorkTaskTypeMeetsThisResourceRequirementItem = suitabilityList
                .stream()
                .collect(Collectors.groupingBy(ProviderRoleTypeWorkTaskTypeSuitability::getParty))
                .entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().stream()
                                .collect(Collectors.toMap(
                                        ProviderRoleTypeWorkTaskTypeSuitability::getWorkTaskType,
                                        item -> {
                                            ResourceRequirementItem resourceRequirementItem = item.getWorkTaskType().getWorkTaskTypeResourceRequirement().mapSuitabilityToItem(item);
                                            Set<ResourceRequirementItem> rriSet = new HashSet<>();
                                            rriSet.add(resourceRequirementItem);
                                            return rriSet;
                                        },
                                        (v1, v2) -> {
                                            v1.addAll(v2);
                                            return v1;
                                        }
                                ))
                ));

        Map<WorkTaskType, Map<ProviderRoleTypeWorkTaskTypeSuitability, ResourceRequirementItem>> workTaskTypeThisSuitabilityMeetsThisRequirementItem = workTaskTypeListMap.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> {
                    WorkTaskTypeResourceRequirement workTaskTypeResourceRequirement = entry.getKey().getWorkTaskTypeResourceRequirement();
                    return entry.getValue().stream().collect(Collectors.toMap(
                            Function.identity(),
                            workTaskTypeResourceRequirement::mapSuitabilityToItem
                    ));
                }
        ));


        Map<WorkTaskType, Map<ResourceRequirementItem, Set<Party>>> workTaskTypeForEachRequirementThesePartiesAreSuitable = reverseInnerMapAndMergeToCollection(workTaskTypeThisSuitabilityMeetsThisRequirementItem, HashSet::new, ProviderRoleTypeWorkTaskTypeSuitability::getParty);

        Map<Map<WorkTaskType, Set<ResourceRequirementItem>>, Set<Party>> valuesRepresentProviderClassifications = pivotMatchingMaps(partyForThisWorkTaskTypeMeetsThisResourceRequirementItem);

        Map<Map<ResourceRequirementItem, Set<Party>>, Set<WorkTaskType>> valuesRepresentWorkTaskTypeClassification = pivotMatchingMaps(workTaskTypeForEachRequirementThesePartiesAreSuitable);

        List<WorkTaskTypeBandwidthClassification> classificationAList = valuesRepresentWorkTaskTypeClassification.entrySet().stream().map(WorkTaskTypeBandwidthClassification::new).toList();
        List<ProviderRoleSuitabilityClassification> classificationBList = valuesRepresentProviderClassifications.entrySet().stream().map(ProviderRoleSuitabilityClassification::new).toList();
        List<GenericBiPartiteNode<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>, BandwidthClassification<Party, WorkTaskType, Set<WorkTaskTypeResourceRequirement>>>> nodeAList = classificationAList.stream().map(classification -> new GenericBiPartiteNode<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>, BandwidthClassification<Party, WorkTaskType, Set<WorkTaskTypeResourceRequirement>>>(classification, null)).toList();
        List<GenericBiPartiteNode<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>, BandwidthClassification<Party, WorkTaskType, Set<WorkTaskTypeResourceRequirement>>>> nodeBList = classificationBList.stream().map(classification -> new GenericBiPartiteNode<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>, BandwidthClassification<Party, WorkTaskType, Set<WorkTaskTypeResourceRequirement>>>(null, classification)).toList();

        return createPartySuitabilityBandwidthGraph(nodeAList, nodeBList);
    }

    private static <T,U,V,W, C extends Collection<V>> @NotNull Map<T, Map<U, C>> reverseInnerMapAndMergeToCollection(Map<T, Map<W, U>> tMapMap, Supplier<C> collectionSupplier, Function<W,V> wvFunction) {
        return tMapMap
                .entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().entrySet().stream()
                                .collect(Collectors.toMap(
                                        Map.Entry::getValue,
                                        e -> {
                                            C vCollection = collectionSupplier.get();
                                            vCollection.add(wvFunction.apply(e.getKey()));
                                            return vCollection;
                                        },
                                        (set1, set2) -> {
                                            set1.addAll(set2);
                                            return set1;
                                        }
                                ))
                ));
    }

    public static @NotNull BandwidthClassificationGraph<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>, DefaultWeightedEdge> createPartySuitabilityBandwidthGraph(List<GenericBiPartiteNode<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>, BandwidthClassification<Party, WorkTaskType, Set<WorkTaskTypeResourceRequirement>>>> nodeAList, List<GenericBiPartiteNode<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>, BandwidthClassification<Party, WorkTaskType, Set<WorkTaskTypeResourceRequirement>>>> nodeBList) {
        WorkTaskTypeClassificationGraph graph = new WorkTaskTypeClassificationGraph();
        nodeAList.forEach(graph::addVertex);
        nodeBList.forEach(graph::addVertex);

        for (GenericBiPartiteNode<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>, BandwidthClassification<Party, WorkTaskType, Set<WorkTaskTypeResourceRequirement>>> nodeA : nodeAList) {
            BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>> typeAReference = nodeA.getTypeAReference();
            Set<Party> uSet = typeAReference.getSetOfU();
            for (GenericBiPartiteNode<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>, BandwidthClassification<Party, WorkTaskType, Set<WorkTaskTypeResourceRequirement>>> nodeB : nodeBList) {
                BandwidthClassification<Party, WorkTaskType, Set<WorkTaskTypeResourceRequirement>> typeBReference = nodeB.getTypeBReference();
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

    private static <T, U> Map<Set<U>, Set<T>> pivotMatchingSets(Map<T, Set<U>> workTaskTypeSetMap) {
        Map<Set<U>, Set<T>> setUsetTMap = new HashMap<>();
        for (Map.Entry<T, Set<U>> workTaskTypeSetEntry : workTaskTypeSetMap.entrySet()) {
            setUsetTMap.computeIfAbsent(workTaskTypeSetEntry.getValue(), k -> new HashSet<>()).add(workTaskTypeSetEntry.getKey());
        }
        return setUsetTMap;
    }
    private static <T, U, V> Map<Map<U, V>, Set<T>> pivotMatchingMaps(Map<T, Map<U, V>> tMapMap) {
        Map<Map<U, V>, Set<T>> setUsetTMap = new HashMap<>();
        for (Map.Entry<T, Map<U, V>> tMapEntry : tMapMap.entrySet()) {
            setUsetTMap.computeIfAbsent(tMapEntry.getValue(), k -> new HashSet<>()).add(tMapEntry.getKey());
        }
        return setUsetTMap;
    }

}
