package com.futuredyme.ServiceLayers.V2.Services.Metrics;

import com.futuredyme.Dto.DataSummaries.*;
import com.futuredyme.Dto.Generic.Graph.BlankNodeGraph;
import com.futuredyme.Dto.Generic.Graph.ClosureDto;
import com.futuredyme.Dto.Generic.Graph.DataNodeDto;
import com.futuredyme.Dto.Generic.Graph.NodeDto;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.LibrarySolvingIdeas.JGraphT.Graphs.WorkTaskTypeClassificationGraph;
import com.futuredyme.LibrarySolvingIdeas.JGraphT.Graphs.WorkTaskTypeProviderBandwidthGraphBuilder;
import com.futuredyme.LibrarySolvingIdeas.JGraphT.Nodes.BiPartiteNode;
import com.futuredyme.Scheduling.Build.Managers.SingletonBuildManager;
import com.futuredyme.Scheduling.Cache.SchedulingWorkProjectSeriesCache;
import com.futuredyme.Scheduling.DataAnalysis.BandwidthClassification;
import com.futuredyme.Scheduling.DataAnalysis.ProviderRoleSuitabilityClassification;
import com.futuredyme.Scheduling.DataAnalysis.WorkTaskTypeBandwidthClassification;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.ProviderRoleAvailabilityService;
import com.futuredyme.ServiceLayers.V2.Services.Time.CycleSubspanGroupService;
import com.futuredyme.ServiceLayers.V2.Services.Time.CycleSubspanService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkProjectSeriesSchemaService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkProjectionService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.Suitability.AssetRoleSuitabilityService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.Suitability.ProviderRoleSuitabilityService;
import jakarta.transaction.Transactional;
import org.jetbrains.annotations.NotNull;
import org.jgrapht.graph.DefaultWeightedEdge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ProviderRoleResourceMetricService {

    private static final Logger logger = LoggerFactory.getLogger(ProviderRoleResourceMetricService.class);

    private final WorkProjectionService workProjectionService;

    private final WorkProjectSeriesSchemaService workProjectSeriesSchemaService;

    private final ProviderRoleSuitabilityService providerRoleSuitabilityService;

    private final ProviderRoleAvailabilityService providerRoleAvailabilityService;

    private final CycleSubspanService cycleSubspanService;

    private final WorkTaskTypeProviderBandwidthGraphBuilder bandwidthGraphBuilder;

    private final SingletonBuildManager singletonBuildManager;

    public ProviderRoleResourceMetricService(WorkProjectionService workProjectionService, WorkProjectSeriesSchemaService workProjectSeriesSchemaService, ProviderRoleSuitabilityService providerRoleSuitabilityService, ProviderRoleAvailabilityService providerRoleAvailabilityService, CycleSubspanGroupService cycleSubspanGroupService, CycleSubspanService cycleSubspanService, AssetRoleSuitabilityService assetRoleSuitabilityService, WorkTaskTypeProviderBandwidthGraphBuilder bandwidthGraphBuilder, SingletonBuildManager singletonBuildManager) {
        this.workProjectionService = workProjectionService;
        this.workProjectSeriesSchemaService = workProjectSeriesSchemaService;
        this.providerRoleSuitabilityService = providerRoleSuitabilityService;
        this.providerRoleAvailabilityService = providerRoleAvailabilityService;
        this.cycleSubspanService = cycleSubspanService;
        this.bandwidthGraphBuilder = bandwidthGraphBuilder;
        this.singletonBuildManager = singletonBuildManager;
    }

    public void buildSchedule() {
        singletonBuildManager.doBuild();
    }


    @Transactional
    public ProjectionClassificationValidationGraph buildBandwidthGraph(Long providerRoleTypeId) {
        WorkTaskTypeClassificationGraph suitabilityBandwidthGraph = bandwidthGraphBuilder.getSuitabilityBandwidthGraph(providerRoleTypeId);
        List<BiPartiteNode<WorkTaskTypeBandwidthClassification, ProviderRoleSuitabilityClassification>> biPartiteNodes = new ArrayList<>(suitabilityBandwidthGraph.vertexSet());
        Map<WorkTaskTypeBandwidthClassification, DataNodeDto<ClassificationDto>> wttNodeMap = new HashMap<>();
        Map<ProviderRoleSuitabilityClassification, DataNodeDto<ClassificationDto>> partyNodeMap = new HashMap<>();

        splitGraphIntoNodeTypeDtoMaps(biPartiteNodes, wttNodeMap, partyNodeMap, "workTaskType", "providerRole", "providerRoleType");
        Map<WorkTaskTypeBandwidthClassification, LinkedHashMap<Set<WorkTaskTypeBandwidthClassification>, Set<ProviderRoleSuitabilityClassification>>> breadthFirstLayerMap = wttNodeMap.keySet().stream()
                .collect(Collectors.toMap(
                        Function.identity(),
                        suitabilityBandwidthGraph::getBreadthFirstConnectedComponent
                ));
        Map<WorkTaskType, Integer> workTaskTypeVolumeMap = getWorkTaskTypeVolumeMap();
        Function<WorkTaskTypeBandwidthClassification, Long> getWttClassificationId = wttClass -> wttNodeMap.get(wttClass).data().getId();
        Function<ProviderRoleSuitabilityClassification, Long> getProviderRoleClassificationId = providerRoleSuitabilityClassification -> partyNodeMap.get(providerRoleSuitabilityClassification).data().getId();
        Map<WorkTaskTypeBandwidthClassification, BandwidthValidationTraversal> validationTraversalMap = createValidationTraersalMap(wttNodeMap, getWttClassificationId, breadthFirstLayerMap, workTaskTypeVolumeMap, getProviderRoleClassificationId);

        Map<Long, BandwidthValidationTraversal> classificationIdToTraversalMap = validationTraversalMap.values().stream().collect(Collectors.toMap(
                BandwidthValidationTraversal::id,
                Function.identity()
        ));


        List<ClosureDto> closureDtoList = getClosureDtoList(suitabilityBandwidthGraph, wttNodeMap, partyNodeMap);

        List<NodeDto> finalDtoList = new ArrayList<>();
        finalDtoList.addAll(wttNodeMap.values());
        finalDtoList.addAll(partyNodeMap.values());

        BlankNodeGraph blankNodeGraph = new BlankNodeGraph(finalDtoList, closureDtoList);
        return new ProjectionClassificationValidationGraph(blankNodeGraph, classificationIdToTraversalMap);

    }

    private static <A extends BandwidthClassification<?,?,?>, B extends BandwidthClassification<?,?,?>> void splitGraphIntoNodeTypeDtoMaps(List<BiPartiteNode<A, B>> biPartiteNodes, Map<A, DataNodeDto<ClassificationDto>> wttNodeMap, Map<B, DataNodeDto<ClassificationDto>> partyNodeMap, String typeA, String typeB, String classificationReference) {
        for (int i = 0; i < biPartiteNodes.size(); i++) {
            BiPartiteNode<A, B> node = biPartiteNodes.get(i);
            Long id = (long) i;
            if (node.isTypeA()) {
                A typeAReference = node.getTypeAReference();
                ClassificationDto classificationDtoA = typeAReference.convertToClassificationDto(
                        () -> id, typeA, classificationReference
                );
                DataNodeDto<ClassificationDto> classificationDtoDataNodeDto = new DataNodeDto<>(
                        classificationDtoA,
                        id,
                        0
                );
                wttNodeMap.put(typeAReference, classificationDtoDataNodeDto);
            } else {
                B typeBReference = node.getTypeBReference();
                ClassificationDto classificationDtoB = typeBReference.convertToClassificationDto(
                        () -> id, typeB, classificationReference
                );
                DataNodeDto<ClassificationDto> classificationDtoDataNodeDto = new DataNodeDto<>(
                        classificationDtoB,
                        id,
                        1
                );
                partyNodeMap.put(typeBReference, classificationDtoDataNodeDto);
            }
        }
    }

    private @NotNull Map<WorkTaskType, Integer> getWorkTaskTypeVolumeMap() {
        SchedulingWorkProjectSeriesCache schedulingWorkProjectSeriesCache = singletonBuildManager.mockBuild();
        return schedulingWorkProjectSeriesCache.getWorkProjectSeriesSet()
                .stream()
                .map(WorkProjectSeries::getWorkProjectSeriesSchema)
                .map(WorkProjectSeriesSchema::getDeliveryAllocations)
                .flatMap(List::stream)
                .collect(Collectors.groupingBy(DeliveryAllocation::getWorkTaskType))
                .entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().stream()
                                .map(DeliveryAllocation::getVolume)
                                .reduce(Integer::sum)
                                .orElse(0)
                ));
    }

    private static @NotNull Map<WorkTaskTypeBandwidthClassification, BandwidthValidationTraversal> createValidationTraersalMap(Map<WorkTaskTypeBandwidthClassification, DataNodeDto<ClassificationDto>> wttNodeMap, Function<WorkTaskTypeBandwidthClassification, Long> getWttClassificationId, Map<WorkTaskTypeBandwidthClassification, LinkedHashMap<Set<WorkTaskTypeBandwidthClassification>, Set<ProviderRoleSuitabilityClassification>>> breadthFirstLayerMap, Map<WorkTaskType, Integer> workTaskTypeVolumeMap, Function<ProviderRoleSuitabilityClassification, Long> getProviderRoleClassificationId) {
        /* 1. Expect a traversal for every node.
        * 2. Expect the root of every traversal to be the only member of the first layer's leftHandSide list.
        * */

        Map<WorkTaskTypeBandwidthClassification, BandwidthValidationTraversal> validationTraversalMap = new HashMap<>();

        for (WorkTaskTypeBandwidthClassification rootClassification : wttNodeMap.keySet()) {
            Long rootClassificationId = getWttClassificationId.apply(rootClassification);
            LinkedHashMap<Set<WorkTaskTypeBandwidthClassification>, Set<ProviderRoleSuitabilityClassification>> orderedConnectedComponent = breadthFirstLayerMap.get(rootClassification);
            List<BandwidthValidationLayer> layersList = new ArrayList<>();
            int accumulatedComponentTaskVolume = 0;
            int accumulatedComponentTaskBandwidth = 0;
            for (Map.Entry<Set<WorkTaskTypeBandwidthClassification>, Set<ProviderRoleSuitabilityClassification>> setSetEntry : orderedConnectedComponent.entrySet()) {
                Set<WorkTaskTypeBandwidthClassification> key = setSetEntry.getKey();
                Set<ProviderRoleSuitabilityClassification> value = setSetEntry.getValue();
                // Add all the tasks into the accumulated volume
                for (WorkTaskTypeBandwidthClassification nextClassification : key) {
                    Set<WorkTaskType> setOfT = nextClassification.getSetOfT();
                    for (WorkTaskType workTaskType : setOfT) {
                        Integer orDefault = workTaskTypeVolumeMap.getOrDefault(workTaskType, 0);
                        accumulatedComponentTaskVolume += orDefault;
                    }
                }
                // Add the newly connected providers into the bandwidth
                for (ProviderRoleSuitabilityClassification providerRoleSuitabilityClassification : value) {
                    Set<Party> setOfT = providerRoleSuitabilityClassification.getSetOfT();
                    accumulatedComponentTaskBandwidth += setOfT.size();
                }
                List<Long> wttClassIdList = key.stream().map(getWttClassificationId).toList();
                List<Long> providerClassIdList = value.stream().map(getProviderRoleClassificationId).toList();
                layersList.add(new BandwidthValidationLayer(
                        rootClassificationId,
                        accumulatedComponentTaskBandwidth - accumulatedComponentTaskVolume,
                        wttClassIdList,
                        providerClassIdList
                ));

            }
            validationTraversalMap.put(rootClassification, new BandwidthValidationTraversal(rootClassificationId, layersList));
        }

        if (validationTraversalMap.size() != wttNodeMap.size()) {
            throw new IllegalStateException("Incorrect number of traversals computed.");
        }

        boolean rootIsCorrectForEveryTraversal = validationTraversalMap.entrySet().stream().allMatch(entry -> {
            Long wttClassId = getWttClassificationId.apply(entry.getKey());
            if (!entry.getValue().id().equals(wttClassId)) {
                return false;
            }
            return entry.getValue().layers().stream().allMatch(layer -> {
                if (layer.rootClassificationId().equals(wttClassId)) return true;
                return false;
            });
        });

        if (!rootIsCorrectForEveryTraversal) {
            throw new IllegalStateException("Incorrect root found!");
        }

        List<Integer> layerCountList = validationTraversalMap.values().stream().map(BandwidthValidationTraversal::layers)
                .map(List::size)
                .toList();

        System.out.println(layerCountList);

        return validationTraversalMap;
    }

    private static @NotNull List<ClosureDto> getClosureDtoList(WorkTaskTypeClassificationGraph suitabilityBandwidthGraph, Map<WorkTaskTypeBandwidthClassification, DataNodeDto<ClassificationDto>> wttNodeMap, Map<ProviderRoleSuitabilityClassification, DataNodeDto<ClassificationDto>> partyNodeMap) {
        List<ClosureDto> closureDtoList = new ArrayList<>();
        List<DefaultWeightedEdge> defaultWeightedEdges = new ArrayList<>(suitabilityBandwidthGraph.edgeSet());
        for (int i = 0; i < defaultWeightedEdges.size(); i++) {
            DefaultWeightedEdge defaultWeightedEdge = defaultWeightedEdges.get(i);
            BiPartiteNode<WorkTaskTypeBandwidthClassification, ProviderRoleSuitabilityClassification> edgeSource = suitabilityBandwidthGraph.getEdgeSource(defaultWeightedEdge);
            BiPartiteNode<WorkTaskTypeBandwidthClassification, ProviderRoleSuitabilityClassification> edgeTarget = suitabilityBandwidthGraph.getEdgeTarget(defaultWeightedEdge);
            DataNodeDto<ClassificationDto> sourceDataNodeDto = wttNodeMap.get(edgeSource.getTypeAReference());
            DataNodeDto<ClassificationDto> targetDtoDataNodeDto = partyNodeMap.get(edgeTarget.getTypeBReference());
            ClosureDto apply = new ClosureDto(
                    (long) i,
                    "classification",
                    sourceDataNodeDto.id(),
                    targetDtoDataNodeDto.id(),
                    1,
                    1F
            );
            closureDtoList.add(apply);
        }
        return closureDtoList;
    }

    public List<WorkTaskTypeProjection> generatePreparedBuild() {
        Map<WorkTaskType, Integer> totalWorkTaskTypeVolumeMap = getWorkTaskTypeVolumeMap();
        return totalWorkTaskTypeVolumeMap.entrySet().stream().map(WorkTaskTypeProjection::extract).toList();
    }


}
