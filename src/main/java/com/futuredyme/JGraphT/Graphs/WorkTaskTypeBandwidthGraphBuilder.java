package com.futuredyme.JGraphT.Graphs;

import com.futuredyme.Dto.Generic.Tertiary.AssetRoleTypeWorkTaskTypeSuitabilityDto;
import com.futuredyme.Dto.Generic.Tertiary.ProviderRoleTypeWorkTaskTypeSuitabilityDto;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Interfaces.SuitabilityEntity;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Roles.Asset.AssetRoleType;
import com.futuredyme.Entities.Roles.Asset.AssetRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Scheduling.Work.Type.ResourceRequirementItem;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeResourceRequirement;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeResourceRequirementRepository;
import com.futuredyme.JGraphT.Nodes.ClassificationNode;
import com.futuredyme.JGraphT.Nodes.GenericClassificationNode;
import com.futuredyme.Scheduling.DataAnalysis.AssetRoleSuitabilityClassification;
import com.futuredyme.Scheduling.DataAnalysis.Classification;
import com.futuredyme.Scheduling.DataAnalysis.ProviderRoleSuitabilityClassification;
import com.futuredyme.Scheduling.DataAnalysis.WorkTaskTypeClassification;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.Suitability.AssetRoleSuitabilityService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.Suitability.ProviderRoleSuitabilityService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.WorkTaskTypeService;
import org.jetbrains.annotations.NotNull;
import org.jgrapht.graph.DefaultWeightedEdge;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

@Component
public class WorkTaskTypeBandwidthGraphBuilder {

    private final ProviderRoleSuitabilityService providerRoleSuitabilityService;

    private final AssetRoleSuitabilityService assetRoleSuitabilityService;
    
    private final WorkTaskTypeService workTaskTypeService;

    private final WorkTaskTypeResourceRequirementRepository workTaskTypeResourceRequirementRepository;

    public WorkTaskTypeBandwidthGraphBuilder(ProviderRoleSuitabilityService providerRoleSuitabilityService, AssetRoleSuitabilityService assetRoleSuitabilityService, WorkTaskTypeService workTaskTypeService,
                                             WorkTaskTypeResourceRequirementRepository workTaskTypeResourceRequirementRepository) {
        this.providerRoleSuitabilityService = providerRoleSuitabilityService;
        this.assetRoleSuitabilityService = assetRoleSuitabilityService;
        this.workTaskTypeService = workTaskTypeService;
        this.workTaskTypeResourceRequirementRepository = workTaskTypeResourceRequirementRepository;
    }

    private static <T, U, V> @NotNull Map<T, Set<V>> reMapListToSet(Map<T, List<U>> collect, Function<U, V> reMapper) {
        return collect.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().stream().map(reMapper)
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

    public @NotNull ClassificationGraph<WorkTaskType, Asset, Set<WorkTaskTypeResourceRequirement>, DefaultWeightedEdge> getAssetSuitabilityBandwidthGraph() {
        Map<WorkTaskTypeResourceRequirement, List<WorkTaskType>> typeResourceRequirementListMap = getWorkTaskTypeResourceRequirementListMap();

        Set<WorkTaskType> noRequirementWorkTaskTypeSet = getNoRequirementWorkTaskTypeSet(typeResourceRequirementListMap, rri -> rri.getAssetRoleType() == null);

        Set<WorkTaskType> allWorkTaskTypesSet = getAllWorkTaskTypesSet(typeResourceRequirementListMap);


        List<AssetRoleTypeWorkTaskTypeSuitabilityDto> exampleDtoList = createDtoExamplesFromRequirements(typeResourceRequirementListMap.keySet(), ResourceRequirementItem::getAssetRoleType, WorkTaskTypeBandwidthGraphBuilder::getAssetRoleTypeSuitabilityExample);
        List<AssetRoleTypeWorkTaskTypeSuitability> suitabilityList = getEntities(exampleDtoList, assetRoleSuitabilityService, getSuitabilityPredicate());
        BiFunction<WorkTaskTypeResourceRequirement, AssetRoleType, ResourceRequirementItem> mapper = WorkTaskTypeResourceRequirement::mapAssetRoleType;

        List<SuitabilityEntity<Asset, WorkTaskType, AssetRoleType>> interfaceList = new ArrayList<>(suitabilityList);

        return handleGenericGraphCreation(WorkTaskTypeClassification::new, AssetRoleSuitabilityClassification::new, interfaceList, mapper, WorkTaskTypeToAssetClassificationGraph::new, noRequirementWorkTaskTypeSet, allWorkTaskTypesSet);

    }

    /**
     * Need to filter out the suitabilities referring to WorkTaskTypes that have no stored requirements - otherwise null pointer in the mapping section.
     * */
    private static @NotNull Predicate<SuitabilityEntity<?, WorkTaskType, ?>> getSuitabilityPredicate() {
        return suitability -> suitability.getRating() > 0 && suitability.getEntityB().getWorkTaskTypeResourceRequirement() != null;
    }

    private @NotNull Map<WorkTaskTypeResourceRequirement, List<WorkTaskType>> getWorkTaskTypeResourceRequirementListMap() {
        return workTaskTypeService
                .getEntityList()
                .stream()
                .filter(wtt -> wtt.getWorkTaskTypeResourceRequirement() != null)
                .collect(Collectors.groupingBy(WorkTaskType::getWorkTaskTypeResourceRequirement));
    }

    private static @NotNull Set<WorkTaskType> getNoRequirementWorkTaskTypeSet(Map<WorkTaskTypeResourceRequirement, List<WorkTaskType>> typeResourceRequirementListMap, Predicate<ResourceRequirementItem> resourceRequirementItemPredicate) {
        return typeResourceRequirementListMap.keySet()
                .stream().filter(workTaskTypeResourceRequirement -> workTaskTypeResourceRequirement.getResourceRequirementItems().stream().allMatch(resourceRequirementItemPredicate))
                .map(typeResourceRequirementListMap::get)
                .flatMap(Collection::stream)
                .collect(Collectors.toSet());
    }

    private static @NotNull Set<WorkTaskType> getAllWorkTaskTypesSet(Map<WorkTaskTypeResourceRequirement, List<WorkTaskType>> typeResourceRequirementListMap) {
        return typeResourceRequirementListMap.values().stream().flatMap(List::stream)
                .collect(Collectors.toCollection(HashSet::new));
    }

    /**
     * Creates a list of example DTOs based on the provided resource requirements.
     *
     * @param <T> The type of the resource requirement item.
     * @param <U> The type of the DTO.
     * @param workTaskTypeResourceRequirements List of work task type resource requirements.
     * @param resourceRequirementItemTFunction Function to extract the resource requirement item.
     * @param dtoCreatorFunction Function to create a DTO from the resource requirement item.
     * @return A list of DTOs.
     */
    private static <T, U> @NotNull List<U> createDtoExamplesFromRequirements(Collection<WorkTaskTypeResourceRequirement> workTaskTypeResourceRequirements, Function<ResourceRequirementItem, T> resourceRequirementItemTFunction, Function<T,U> dtoCreatorFunction) {
        return workTaskTypeResourceRequirements.stream()
                .map(WorkTaskTypeResourceRequirement::getResourceRequirementItems)
                .flatMap(List::stream)
                .map(resourceRequirementItemTFunction)
                .filter(Objects::nonNull)
                .map(dtoCreatorFunction)
                .toList();
    }

    private static AssetRoleTypeWorkTaskTypeSuitabilityDto getAssetRoleTypeSuitabilityExample(AssetRoleType assetRoleType) {
        return new AssetRoleTypeWorkTaskTypeSuitabilityDto(
                null,null,null,
                assetRoleType.getId(), null, null, null, null);
    }

    private static <Entity extends SelfSerializing<Entity, Dto, Long> & SuitabilityEntity<?,T,?>, Dto extends DtoWrapper<Entity, Dto, Long>, T extends LongIdentifiable> @NotNull List<Entity> getEntities(List<Dto> list, AbstractBaseService<Entity, Dto, Long> service, Predicate<SuitabilityEntity<?,T,?>> suitabilityPredicate) {
        return service.getEntitiesFromDtoExampleList(list).stream()
                .filter(suitabilityPredicate)
                .toList();
    }

    private static <T extends LongIdentifiable, U> @NotNull ClassificationGraph<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>, DefaultWeightedEdge> handleGenericGraphCreation(
            Function<Map.Entry<Map<ResourceRequirementItem, Set<T>>, Set<WorkTaskType>>, Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>> wttClassMapper,
            Function<Map.Entry<Map<WorkTaskType, Set<ResourceRequirementItem>>, Set<T>>, Classification<T, WorkTaskType, Set<WorkTaskTypeResourceRequirement>>> uClassMapper,
            List<SuitabilityEntity<T, WorkTaskType, U>> suitabilityList,
            BiFunction<WorkTaskTypeResourceRequirement, U, ResourceRequirementItem> suitabilityMapper,
            Supplier<ClassificationGraph<WorkTaskType,T,Set<WorkTaskTypeResourceRequirement>,DefaultWeightedEdge>> graphSupplier,
            Set<WorkTaskType> noRequirementItemWorkTaskTypeSet,
            Set<WorkTaskType> allWorkTaskTypesMutableSet
    ) {
        Set<ResourceRequirementItem> emptyRequirementItemSet = new HashSet<>();
        Set<T> emptyTSet = new HashSet<>();
        allWorkTaskTypesMutableSet.removeAll(noRequirementItemWorkTaskTypeSet);

        Map<WorkTaskType, List<SuitabilityEntity<T, WorkTaskType, U>>> workTaskTypeListMap = suitabilityList
                .stream()
                .collect(Collectors.groupingBy(SuitabilityEntity::getEntityB));
        allWorkTaskTypesMutableSet.removeAll(workTaskTypeListMap.keySet());
        Map<WorkTaskTypeResourceRequirement, List<WorkTaskType>> typeResourceRequirementListMap = allWorkTaskTypesMutableSet.stream().collect(Collectors.groupingBy(WorkTaskType::getWorkTaskTypeResourceRequirement));
        Map<Map<ResourceRequirementItem, Set<T>>, Set<WorkTaskType>> workTaskTypesWithNoMetRequirements = typeResourceRequirementListMap.entrySet().stream().collect(Collectors.toMap(
                entry -> entry.getKey().getResourceRequirementItems().stream().collect(Collectors.toMap(
                        rri -> rri,
                        rri -> new HashSet<>()
                )),
                entry -> new HashSet<>(entry.getValue())
        ));

        Map<T, Map<WorkTaskType, Set<ResourceRequirementItem>>> tForThisWorkTaskTypeMeetsThisResourceRequirementItem = getSuitabilityMapMap(suitabilityList, suitabilityMapper);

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


        Map<WorkTaskType, Map<ResourceRequirementItem, Set<T>>> workTaskTypeForEachRequirementTheseTsAreSuitable = reverseInnerMapAndMergeToCollection(workTaskTypeThisSuitabilityMeetsThisRequirementItem, HashSet::new, SuitabilityEntity::getEntityA);

        Map<Map<WorkTaskType, Set<ResourceRequirementItem>>, Set<T>> valuesRepresentTClassifications = pivotMatchingMaps(tForThisWorkTaskTypeMeetsThisResourceRequirementItem);

        Map<Map<ResourceRequirementItem, Set<T>>, Set<WorkTaskType>> valuesRepresentWorkTaskTypeClassification = pivotMatchingMaps(workTaskTypeForEachRequirementTheseTsAreSuitable);

        // We now add to the classifiable WorkTaskTypes, all the WTT that either have no met requirements, or no requirements of Type T.
        Map<Map<ResourceRequirementItem, Set<T>>, Set<WorkTaskType>> workTaskTypeClassificationMapWithEdgeCaseSets = new HashMap<>(valuesRepresentWorkTaskTypeClassification);
        workTaskTypeClassificationMapWithEdgeCaseSets.put(new HashMap<>(), noRequirementItemWorkTaskTypeSet);
        workTaskTypeClassificationMapWithEdgeCaseSets.putAll(workTaskTypesWithNoMetRequirements);

        List<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>> classificationAList = workTaskTypeClassificationMapWithEdgeCaseSets.entrySet().stream().map(wttClassMapper).toList();
        List<Classification<T, WorkTaskType, Set<WorkTaskTypeResourceRequirement>>> classificationBList = valuesRepresentTClassifications.entrySet().stream().map(uClassMapper).toList();
        List<ClassificationNode<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>> nodeAList = classificationAList.stream().map(classification -> (ClassificationNode<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>) new GenericClassificationNode<>(classification, null)).toList();
        List<ClassificationNode<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>> nodeBList = classificationBList.stream().map(classification -> (ClassificationNode<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>) new GenericClassificationNode<>(null, classification)).toList();


        return createClassificationBandwidthGraph(nodeAList, nodeBList, graphSupplier);
    }

    private static <T, U> @NotNull Map<T, Map<WorkTaskType, Set<ResourceRequirementItem>>> getSuitabilityMapMap(List<SuitabilityEntity<T, WorkTaskType, U>> suitabilityList, BiFunction<WorkTaskTypeResourceRequirement, U, ResourceRequirementItem> suitabilityMapper) {
        Map<T, List<SuitabilityEntity<T, WorkTaskType, U>>> firstMap = suitabilityList
                .stream()
                .collect(Collectors.groupingBy(SuitabilityEntity::getEntityA));
                return firstMap.entrySet().stream()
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

    private static <T, U, V> Map<Map<U, V>, Set<T>> pivotMatchingMaps(Map<T, Map<U, V>> tMapMap) {
        Map<Map<U, V>, Set<T>> setUsetTMap = new HashMap<>();
        for (Map.Entry<T, Map<U, V>> tMapEntry : tMapMap.entrySet()) {
            setUsetTMap.computeIfAbsent(tMapEntry.getValue(), k -> new HashSet<>()).add(tMapEntry.getKey());
        }
        return setUsetTMap;
    }

    public static <T extends LongIdentifiable,U extends LongIdentifiable,V,E> @NotNull ClassificationGraph<T, U, V, E> createClassificationBandwidthGraph(List<ClassificationNode<T,U,V>> nodeAList, List<ClassificationNode<T,U,V>> nodeBList, Supplier<ClassificationGraph<T,U,V,E>> graphSupplier) {
        ClassificationGraph<T, U, V, E> graph = graphSupplier.get();
        nodeAList.forEach(graph::addVertex);
        nodeBList.forEach(graph::addVertex);

        for (ClassificationNode<T, U, V> nodeA : nodeAList) {
            Classification<T, U, V> typeAReference = nodeA.getTypeAReference();
            Set<U> uSet = typeAReference.getSetOfU();
            for (ClassificationNode<T, U, V> nodeB : nodeBList) {
                Classification<U, T, V> typeBReference = nodeB.getTypeBReference();
                Set<U> tSet = typeBReference.getSetOfT();
                if (uSet.containsAll(tSet)) {
                    graph.addEdge(nodeA, nodeB);
                }
            }
        }

        return graph;
    }

    public @NotNull ClassificationGraph<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>, DefaultWeightedEdge> getPartySuitabilityBandwidthGraph() {
        Map<WorkTaskTypeResourceRequirement, List<WorkTaskType>> workTaskTypeResourceRequirementListMap = getWorkTaskTypeResourceRequirementListMap();

        Set<WorkTaskType> noRequirementWorkTaskTypeSet = getNoRequirementWorkTaskTypeSet(workTaskTypeResourceRequirementListMap, rri -> rri.getProviderRoleType() == null);

        Set<WorkTaskType> allWorkTaskTypesSet = getAllWorkTaskTypesSet(workTaskTypeResourceRequirementListMap);

        List<ProviderRoleTypeWorkTaskTypeSuitabilityDto> list = createDtoExamplesFromRequirements(workTaskTypeResourceRequirementListMap.keySet(), ResourceRequirementItem::getProviderRoleType, WorkTaskTypeBandwidthGraphBuilder::getProviderRoleTypeExampleForQuery);
        List<ProviderRoleTypeWorkTaskTypeSuitability> suitabilityList = getEntities(list, providerRoleSuitabilityService, getSuitabilityPredicate());
        List<SuitabilityEntity<Party, WorkTaskType, ProviderRoleType>> interfaceList = new ArrayList<>(suitabilityList);

        BiFunction<WorkTaskTypeResourceRequirement, ProviderRoleType, ResourceRequirementItem> mapper = WorkTaskTypeResourceRequirement::mapProviderRoleType;

        return handleGenericGraphCreation(WorkTaskTypeClassification::new, ProviderRoleSuitabilityClassification::new, interfaceList, mapper, WorkTaskTypeToPartyClassificationGraph::new, noRequirementWorkTaskTypeSet, allWorkTaskTypesSet);
    }

    private static ProviderRoleTypeWorkTaskTypeSuitabilityDto getProviderRoleTypeExampleForQuery(ProviderRoleType providerRoleType) {
        return new ProviderRoleTypeWorkTaskTypeSuitabilityDto.Builder()
                .providerRoleTypeId(providerRoleType.getId())
                .build();
    }

}
