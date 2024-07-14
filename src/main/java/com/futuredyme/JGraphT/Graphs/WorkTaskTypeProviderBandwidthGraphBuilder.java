package com.futuredyme.JGraphT.Graphs;

import com.futuredyme.Dto.Generic.Tertiary.ProviderRoleTypeWorkTaskTypeSuitabilityDto;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Interfaces.SuitabilityEntity;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Scheduling.Work.Type.ResourceRequirementItem;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeResourceRequirement;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeResourceRequirementRepository;
import com.futuredyme.JGraphT.Nodes.ClassificationNode;
import com.futuredyme.JGraphT.Nodes.GenericClassificationNode;
import com.futuredyme.Scheduling.DataAnalysis.BandwidthClassification;
import com.futuredyme.Scheduling.DataAnalysis.ProviderRoleSuitabilityClassification;
import com.futuredyme.Scheduling.DataAnalysis.WorkTaskTypeBandwidthClassification;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.ProviderRoleTypeService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.Suitability.ProviderRoleSuitabilityService;
import org.jetbrains.annotations.NotNull;
import org.jgrapht.graph.DefaultWeightedEdge;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.BiFunction;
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

        BiFunction<WorkTaskTypeResourceRequirement, ProviderRoleType, ResourceRequirementItem> mapper = WorkTaskTypeResourceRequirement::mapProviderRoleType;

        List<SuitabilityEntity<Party, WorkTaskType, ProviderRoleType>> interfcaeList = new ArrayList<>(suitabilityList);

        return handleGenericGraphCreation(WorkTaskTypeBandwidthClassification::new, ProviderRoleSuitabilityClassification::new, interfcaeList, mapper, WorkTaskTypeToPartyClassificationGraph::new);

    }

    private static <T extends LongIdentifiable, U> @NotNull BandwidthClassificationGraph<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>, DefaultWeightedEdge> handleGenericGraphCreation(
            Function<Map.Entry<Map<ResourceRequirementItem, Set<T>>, Set<WorkTaskType>>, BandwidthClassification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>> wttClassMapper,
            Function<Map.Entry<Map<WorkTaskType, Set<ResourceRequirementItem>>, Set<T>>, BandwidthClassification<T, WorkTaskType, Set<WorkTaskTypeResourceRequirement>>> uClassMapper,
            List<SuitabilityEntity<T, WorkTaskType, U>> suitabilityList,
            BiFunction<WorkTaskTypeResourceRequirement, U, ResourceRequirementItem> suitabilityMapper,
            Supplier<BandwidthClassificationGraph<WorkTaskType,T,Set<WorkTaskTypeResourceRequirement>,DefaultWeightedEdge>> graphSupplier
    ) {
        Map<WorkTaskType, List<SuitabilityEntity<T, WorkTaskType, U>>> workTaskTypeListMap = suitabilityList
                .stream()
                .collect(Collectors.groupingBy(SuitabilityEntity::getEntityB));


        List<SuitabilityEntity<T, WorkTaskType, U>> suitabilityInterfaceList = new ArrayList<>(suitabilityList);

        Map<T, Map<WorkTaskType, Set<ResourceRequirementItem>>> partyForThisWorkTaskTypeMeetsThisResourceRequirementItem = getSuitabilityMapMap(suitabilityList, suitabilityMapper);

        Map<WorkTaskType, Map<SuitabilityEntity<T,WorkTaskType,U>, ResourceRequirementItem>> workTaskTypeThisSuitabilityMeetsThisRequirementItem = workTaskTypeListMap.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> {
                    WorkTaskTypeResourceRequirement workTaskTypeResourceRequirement = entry.getKey().getWorkTaskTypeResourceRequirement();
                    return entry.getValue().stream().collect(Collectors.toMap(
                            Function.identity(),
                            listItem -> suitabilityMapper.apply(workTaskTypeResourceRequirement, listItem.getEntityC())
                    ));
                }
        ));


        Map<WorkTaskType, Map<ResourceRequirementItem, Set<T>>> workTaskTypeForEachRequirementThesePartiesAreSuitable = reverseInnerMapAndMergeToCollection(workTaskTypeThisSuitabilityMeetsThisRequirementItem, HashSet::new, SuitabilityEntity::getEntityA);

        Map<Map<WorkTaskType, Set<ResourceRequirementItem>>, Set<T>> valuesRepresentProviderClassifications = pivotMatchingMaps(partyForThisWorkTaskTypeMeetsThisResourceRequirementItem);

        Map<Map<ResourceRequirementItem, Set<T>>, Set<WorkTaskType>> valuesRepresentWorkTaskTypeClassification = pivotMatchingMaps(workTaskTypeForEachRequirementThesePartiesAreSuitable);

        List<BandwidthClassification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>> classificationAList = valuesRepresentWorkTaskTypeClassification.entrySet().stream().map(wttClassMapper).toList();
        List<BandwidthClassification<T, WorkTaskType, Set<WorkTaskTypeResourceRequirement>>> classificationBList = valuesRepresentProviderClassifications.entrySet().stream().map(uClassMapper).toList();
        List<ClassificationNode<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>> nodeAList = classificationAList.stream().map(classification -> (ClassificationNode<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>) new GenericClassificationNode<>(classification, null)).toList();
        List<ClassificationNode<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>> nodeBList = classificationBList.stream().map(classification -> (ClassificationNode<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>) new GenericClassificationNode<>(null, classification)).toList();


        return createClassificationBandwidthGraph(nodeAList, nodeBList, graphSupplier);
    }

    private static <T, U> @NotNull Map<T, Map<WorkTaskType, Set<ResourceRequirementItem>>> getSuitabilityMapMap(List<SuitabilityEntity<T, WorkTaskType, U>> suitabilityList, BiFunction<WorkTaskTypeResourceRequirement, U, ResourceRequirementItem> suitabilityMapper) {
        return suitabilityList
                .stream()
                .collect(Collectors.groupingBy(SuitabilityEntity::getEntityA))
                .entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().stream()
                                .collect(Collectors.toMap(
                                        SuitabilityEntity::getEntityB,
                                        item -> {
                                            ResourceRequirementItem resourceRequirementItem = suitabilityMapper.apply(item.getEntityB().getWorkTaskTypeResourceRequirement(), item.getEntityC());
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

    public static <T extends LongIdentifiable,U extends LongIdentifiable,V,E> @NotNull BandwidthClassificationGraph<T, U, V, E> createClassificationBandwidthGraph(List<ClassificationNode<T,U,V>> nodeAList, List<ClassificationNode<T,U,V>> nodeBList, Supplier<BandwidthClassificationGraph<T,U,V,E>> graphSupplier) {
        BandwidthClassificationGraph<T, U, V, E> graph = graphSupplier.get();
        nodeAList.forEach(graph::addVertex);
        nodeBList.forEach(graph::addVertex);

        for (ClassificationNode<T, U, V> nodeA : nodeAList) {
            BandwidthClassification<T, U, V> typeAReference = nodeA.getTypeAReference();
            Set<U> uSet = typeAReference.getSetOfU();
            for (ClassificationNode<T, U, V> nodeB : nodeBList) {
                BandwidthClassification<U, T, V> typeBReference = nodeB.getTypeBReference();
                Set<U> tSet = typeBReference.getSetOfT();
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
