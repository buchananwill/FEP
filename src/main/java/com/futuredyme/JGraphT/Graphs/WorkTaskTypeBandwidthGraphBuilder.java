package com.futuredyme.JGraphT.Graphs;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Interfaces.SuitabilityEntity;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.WorkTaskTypeResourceRequirement;
import com.futuredyme.ServiceLayers.Repositories.WorkTaskTypeToAssetClassificationSetRepository;
import com.futuredyme.JGraphT.Nodes.ClassificationNode;
import com.futuredyme.JGraphT.Nodes.GenericClassificationNode;
import com.futuredyme.Scheduling.DataAnalysis.Classification;
import com.futuredyme.ServiceLayers.Repositories.AssetToWorkTaskTypeClassificationSetRepository;
import com.futuredyme.ServiceLayers.Repositories.PartyToWorkTaskTypeClassificationSetRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkTaskTypeToPartyClassificationSetRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import org.jetbrains.annotations.NotNull;
import org.jgrapht.graph.DefaultWeightedEdge;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.Predicate;
import java.util.function.Supplier;

@Component
public class WorkTaskTypeBandwidthGraphBuilder {

    private final WorkTaskTypeToAssetClassificationSetRepository workTaskTypeToAssetClassificationSetRepository;
    private final WorkTaskTypeToPartyClassificationSetRepository workTaskTypeToPartyClassificationSetRepository;
    private final PartyToWorkTaskTypeClassificationSetRepository partyToWorkTaskTypeClassificationSetRepository;
    private final AssetToWorkTaskTypeClassificationSetRepository assetToWorkTaskTypeClassificationSetRepository;

    public WorkTaskTypeBandwidthGraphBuilder(WorkTaskTypeToAssetClassificationSetRepository workTaskTypeToAssetClassificationSetRepository,
                                             WorkTaskTypeToPartyClassificationSetRepository workTaskTypeToPartyClassificationSetRepository,
                                             PartyToWorkTaskTypeClassificationSetRepository partyToWorkTaskTypeClassificationSetRepository,
                                             AssetToWorkTaskTypeClassificationSetRepository assetToWorkTaskTypeClassificationSetRepository) {
        this.workTaskTypeToAssetClassificationSetRepository = workTaskTypeToAssetClassificationSetRepository;
        this.workTaskTypeToPartyClassificationSetRepository = workTaskTypeToPartyClassificationSetRepository;
        this.partyToWorkTaskTypeClassificationSetRepository = partyToWorkTaskTypeClassificationSetRepository;
        this.assetToWorkTaskTypeClassificationSetRepository = assetToWorkTaskTypeClassificationSetRepository;
    }

    private static <Entity extends SelfSerializing<Entity, Dto, Long> & SuitabilityEntity<?,T,?>, Dto extends DtoWrapper<Entity, Dto, Long>, T extends LongIdentifiable> @NotNull List<Entity> getEntities(List<Dto> list, AbstractBaseService<Entity, Dto, Long> service, Predicate<SuitabilityEntity<?,T,?>> suitabilityPredicate) {
        return service.getEntitiesFromDtoExampleList(list).stream()
                .filter(suitabilityPredicate)
                .toList();
    }

    public @NotNull ClassificationGraph<WorkTaskType, Asset, Set<WorkTaskTypeResourceRequirement>, DefaultWeightedEdge> getAssetSuitabilityBandwidthGraph() {
        return handleGenericGraphCreation(this::getWorkTaskTypeToAssetClassificationSets, this::getAssetToWorkTaskTypeClassificationSets, WorkTaskTypeToAssetClassificationGraph::new);

    }

    private static <T extends LongIdentifiable> @NotNull ClassificationGraph<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>, DefaultWeightedEdge> handleGenericGraphCreation(
            Supplier<Set<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>>> wttClassSetSupplier,
            Supplier<Set<Classification<T, WorkTaskType, Set<WorkTaskTypeResourceRequirement>>>> uClassSetSupplier,
            Supplier<ClassificationGraph<WorkTaskType,T,Set<WorkTaskTypeResourceRequirement>,DefaultWeightedEdge>> graphSupplier
    ) {
        List<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>> classificationAList = new ArrayList<>(wttClassSetSupplier.get());
        List<Classification<T, WorkTaskType, Set<WorkTaskTypeResourceRequirement>>> classificationBList = new ArrayList<>(uClassSetSupplier.get());
        List<ClassificationNode<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>> nodeAList = classificationAList.stream().map(classification -> (ClassificationNode<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>) new GenericClassificationNode<>(classification, null)).toList();
        List<ClassificationNode<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>> nodeBList = classificationBList.stream().map(classification -> (ClassificationNode<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>) new GenericClassificationNode<>(null, classification)).toList();

        return createClassificationBandwidthGraph(nodeAList, nodeBList, graphSupplier);
    }

    private Set<Classification<WorkTaskType, Asset, Set<WorkTaskTypeResourceRequirement>>> getWorkTaskTypeToAssetClassificationSets() {
        return new HashSet<>(workTaskTypeToAssetClassificationSetRepository.findAll());
    }

    private Set<Classification<Asset, WorkTaskType, Set<WorkTaskTypeResourceRequirement>>> getAssetToWorkTaskTypeClassificationSets() {
        return new HashSet<>(assetToWorkTaskTypeClassificationSetRepository.findAll());
    }

    private static <T extends LongIdentifiable,U extends LongIdentifiable,V,E> @NotNull ClassificationGraph<T, U, V, E> createClassificationBandwidthGraph(List<ClassificationNode<T,U,V>> nodeAList, List<ClassificationNode<T,U,V>> nodeBList, Supplier<ClassificationGraph<T,U,V,E>> graphSupplier) {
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

        return handleGenericGraphCreation(this::getWorkTaskTypeToPartyClassificationSets, this::getPartyToWorkTaskTypeClassificationSets, WorkTaskTypeToPartyClassificationGraph::new);
    }

    private Set<Classification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>> getWorkTaskTypeToPartyClassificationSets() {
        return new HashSet<>(workTaskTypeToPartyClassificationSetRepository.findAll());
    }

    private Set<Classification<Party, WorkTaskType, Set<WorkTaskTypeResourceRequirement>>> getPartyToWorkTaskTypeClassificationSets() {
        return new HashSet<>(partyToWorkTaskTypeClassificationSetRepository.findAll());
    }



}
