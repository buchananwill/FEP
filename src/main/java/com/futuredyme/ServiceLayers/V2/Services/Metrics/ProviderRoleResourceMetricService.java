package com.futuredyme.ServiceLayers.V2.Services.Metrics;

import com.futuredyme.Dto.DataSummaries.*;
import com.futuredyme.Dto.Generic.Graph.BlankNodeGraph;
import com.futuredyme.Dto.Generic.Graph.ClosureDto;
import com.futuredyme.Dto.Generic.Graph.DataNodeDto;
import com.futuredyme.Dto.Generic.Graph.NodeDto;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.JGraphT.Graphs.WorkTaskTypeClassificationGraph;
import com.futuredyme.JGraphT.Graphs.WorkTaskTypeProviderBandwidthGraphBuilder;
import com.futuredyme.JGraphT.Nodes.BiPartiteNode;
import com.futuredyme.Scheduling.Build.Managers.BuildDataQueries;
import com.futuredyme.Scheduling.Build.Managers.SingletonBuildManager;
import com.futuredyme.Scheduling.DataAnalysis.BandwidthClassification;
import com.futuredyme.Scheduling.DataAnalysis.ProviderRoleSuitabilityClassification;
import com.futuredyme.Scheduling.DataAnalysis.WorkTaskTypeBandwidthClassification;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.ProviderRoleAvailabilityService;
import com.futuredyme.ServiceLayers.V2.Services.Time.CycleSubspanService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkProjectSeriesSchemaService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.Suitability.ProviderRoleSuitabilityService;
import jakarta.transaction.Transactional;
import org.jetbrains.annotations.NotNull;
import org.jgrapht.graph.DefaultWeightedEdge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

@Service
public class ProviderRoleResourceMetricService {

    private static final Logger logger = LoggerFactory.getLogger(ProviderRoleResourceMetricService.class);

    private final WorkProjectSeriesSchemaService workProjectSeriesSchemaService;

    private final ProviderRoleSuitabilityService providerRoleSuitabilityService;

    private final ProviderRoleAvailabilityService providerRoleAvailabilityService;

    private final CycleSubspanService cycleSubspanService;

    private final WorkTaskTypeProviderBandwidthGraphBuilder bandwidthGraphBuilder;

    private final SingletonBuildManager singletonBuildManager;

    public ProviderRoleResourceMetricService(WorkProjectSeriesSchemaService workProjectSeriesSchemaService, ProviderRoleSuitabilityService providerRoleSuitabilityService, ProviderRoleAvailabilityService providerRoleAvailabilityService, CycleSubspanService cycleSubspanService, WorkTaskTypeProviderBandwidthGraphBuilder bandwidthGraphBuilder, SingletonBuildManager singletonBuildManager) {
        this.workProjectSeriesSchemaService = workProjectSeriesSchemaService;
        this.providerRoleSuitabilityService = providerRoleSuitabilityService;
        this.providerRoleAvailabilityService = providerRoleAvailabilityService;
        this.cycleSubspanService = cycleSubspanService;
        this.bandwidthGraphBuilder = bandwidthGraphBuilder;
        this.singletonBuildManager = singletonBuildManager;
    }

    public void buildSchedule(Long cycleId, Boolean saveBuild) {
        singletonBuildManager.doBuild(cycleId, saveBuild);
    }


    @Transactional
    public ProjectionClassificationValidationGraph buildBandwidthGraph(Long cycleId) {
        WorkTaskTypeClassificationGraph suitabilityBandwidthGraph = bandwidthGraphBuilder.getSuitabilityBandwidthGraph();
        List<BiPartiteNode<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>, ProviderRoleSuitabilityClassification>> biPartiteNodes = new ArrayList<>(suitabilityBandwidthGraph.vertexSet());
        Map<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>, DataNodeDto<ClassificationDto>> wttNodeMap = new HashMap<>();
        Map<ProviderRoleSuitabilityClassification, DataNodeDto<ClassificationDto>> partyNodeMap = new HashMap<>();

        splitGraphIntoNodeTypeDtoMaps(biPartiteNodes, wttNodeMap, partyNodeMap, "workTaskType", "providerRole", "providerRoleType", null);
        Map<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>, LinkedHashMap<Set<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>, Set<ProviderRoleSuitabilityClassification>>> breadthFirstLayerMap = wttNodeMap.keySet().stream()
                .collect(Collectors.toMap(
                        Function.identity(),
                        suitabilityBandwidthGraph::getBreadthFirstConnectedComponent
                ));
        Map<WorkTaskType, Integer> workTaskTypeVolumeMap = getWorkTaskTypeVolumeMap(cycleId);
        Function<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>, Long> getWttClassificationId = wttClass -> wttNodeMap.get(wttClass).data().getId();
        Function<ProviderRoleSuitabilityClassification, Long> getProviderRoleClassificationId = providerRoleSuitabilityClassification -> partyNodeMap.get(providerRoleSuitabilityClassification).data().getId();
        Map<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>, BandwidthValidationTraversal> validationTraversalMap = createValidationTraversalMap(wttNodeMap, getWttClassificationId, breadthFirstLayerMap, workTaskTypeVolumeMap, getProviderRoleClassificationId);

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

    private static <A extends BandwidthClassification<?,?,?>, B extends BandwidthClassification<?,?,?>> void splitGraphIntoNodeTypeDtoMaps(List<BiPartiteNode<A, B>> biPartiteNodes, Map<A, DataNodeDto<ClassificationDto>> wttNodeMap, Map<B, DataNodeDto<ClassificationDto>> partyNodeMap, String typeA, String typeB, String classificationReference, Function<BiPartiteNode<A, B>, Long> idGetter) {
        for (int i = 0; i < biPartiteNodes.size(); i++) {
            BiPartiteNode<A, B> node = biPartiteNodes.get(i);
            Long id = (long) i;
            Supplier<Long> idSupplier = idGetter != null ? () -> idGetter.apply(node) : () -> id;
            if (node.isTypeA()) {
                A typeAReference = node.getTypeAReference();
                ClassificationDto classificationDtoA = typeAReference.convertToClassificationDto(
                        idSupplier, typeA, classificationReference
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
                        idSupplier, typeB, classificationReference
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

    private @NotNull Map<WorkTaskType, Integer> getWorkTaskTypeVolumeMap(Long cycleId) {
        BuildDataQueries buildDataQueries = singletonBuildManager.mockBuild(cycleId);

        return buildDataQueries.getWorkTaskTypeVolumeMap();
    }

    private static @NotNull Map<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>, BandwidthValidationTraversal> createValidationTraversalMap(Map<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>, DataNodeDto<ClassificationDto>> wttNodeMap, Function<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>, Long> getWttClassificationId, Map<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>, LinkedHashMap<Set<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>, Set<ProviderRoleSuitabilityClassification>>> breadthFirstLayerMap, Map<WorkTaskType, Integer> workTaskTypeVolumeMap, Function<ProviderRoleSuitabilityClassification, Long> getProviderRoleClassificationId) {

        Map<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>, BandwidthValidationTraversal> validationTraversalMap = new HashMap<>();

        for (BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement> rootClassification : wttNodeMap.keySet()) {
            Long rootClassificationId = getWttClassificationId.apply(rootClassification);
            LinkedHashMap<Set<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>, Set<ProviderRoleSuitabilityClassification>> orderedConnectedComponent = breadthFirstLayerMap.get(rootClassification);
            List<BandwidthValidationLayer> layersList = new ArrayList<>();
            int accumulatedComponentTaskVolume = 0;
            int accumulatedComponentTaskBandwidth = 0;
            for (Map.Entry<Set<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>, Set<ProviderRoleSuitabilityClassification>> setSetEntry : orderedConnectedComponent.entrySet()) {
                Set<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>> key = setSetEntry.getKey();
                Set<ProviderRoleSuitabilityClassification> value = setSetEntry.getValue();
                // Add all the tasks into the accumulated volume
                for (BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement> nextClassification : key) {
                    Set<WorkTaskType> setOfT = nextClassification.getSetOfT();
                    for (WorkTaskType workTaskType : setOfT) {
                        Integer orDefault = workTaskTypeVolumeMap.getOrDefault(workTaskType, 0);
                        accumulatedComponentTaskVolume += orDefault;
                    }
                }
                // Add the newly connected providers into the bandwidth
                for (ProviderRoleSuitabilityClassification providerRoleSuitabilityClassification : value) {
                    Set<Party> setOfT = providerRoleSuitabilityClassification.getSetOfT();
                    long countRelevantAvailabilities = setOfT.stream().map(Party::getProviderRoleAvailabilities)
                            .flatMap(Collection::stream)
                            .filter(availability -> availability.getProviderRole().getType().equals(providerRoleSuitabilityClassification.getClassificationReference()))
                            .count();
                    accumulatedComponentTaskBandwidth += (int) countRelevantAvailabilities;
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

        List<Integer> layerCountList = validationTraversalMap.values().stream().map(BandwidthValidationTraversal::layers)
                .map(List::size)
                .toList();

        System.out.println(layerCountList);

        return validationTraversalMap;
    }

    private static @NotNull List<ClosureDto> getClosureDtoList(WorkTaskTypeClassificationGraph suitabilityBandwidthGraph, Map<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>, DataNodeDto<ClassificationDto>> wttNodeMap, Map<ProviderRoleSuitabilityClassification, DataNodeDto<ClassificationDto>> partyNodeMap) {
        List<ClosureDto> closureDtoList = new ArrayList<>();
        List<DefaultWeightedEdge> defaultWeightedEdges = new ArrayList<>(suitabilityBandwidthGraph.edgeSet());
        for (int i = 0; i < defaultWeightedEdges.size(); i++) {
            DefaultWeightedEdge defaultWeightedEdge = defaultWeightedEdges.get(i);
            BiPartiteNode<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>, ProviderRoleSuitabilityClassification> edgeSource = suitabilityBandwidthGraph.getEdgeSource(defaultWeightedEdge);
            BiPartiteNode<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>, ProviderRoleSuitabilityClassification> edgeTarget = suitabilityBandwidthGraph.getEdgeTarget(defaultWeightedEdge);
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

    public List<WorkTaskTypeProjection> generatePreparedBuild(Long cycleId) {
        Map<WorkTaskType, Integer> totalWorkTaskTypeVolumeMap = getWorkTaskTypeVolumeMap(cycleId);
        return totalWorkTaskTypeVolumeMap.entrySet().stream().map(WorkTaskTypeProjection::extract).toList();
    }


}
