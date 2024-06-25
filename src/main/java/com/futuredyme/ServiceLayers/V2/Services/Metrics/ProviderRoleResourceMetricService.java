package com.futuredyme.ServiceLayers.V2.Services.Metrics;

import com.futuredyme.Dto.Bespoke.Nivo.NivoNetwork;
import com.futuredyme.Dto.DataSummaries.ClassificationDto;
import com.futuredyme.Dto.DataSummaries.WorkTaskTypeProjection;
import com.futuredyme.Dto.Generic.Graph.ClosureDto;
import com.futuredyme.Dto.Generic.Graph.DataNodeDto;
import com.futuredyme.Dto.Generic.Graph.GraphDto;
import com.futuredyme.Dto.Generic.Tertiary.ProviderRoleDto;
import com.futuredyme.Dto.Generic.Types.ProviderRoleTypeDto;
import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.LibrarySolvingIdeas.JGraphT.Graphs.WorkTaskTypeClassificationGraph;
import com.futuredyme.LibrarySolvingIdeas.JGraphT.Graphs.WorkTaskTypeProviderBandwidthGraphBuilder;
import com.futuredyme.LibrarySolvingIdeas.JGraphT.Nodes.BiPartiteNode;
import com.futuredyme.Scheduling.Build.Managers.SingletonBuildManager;
import com.futuredyme.Scheduling.Cache.SchedulingWorkProjectSeriesCache;
import com.futuredyme.Scheduling.DataAnalysis.AbstractBandwidthClassification;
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
import org.jgrapht.graph.DefaultWeightedEdge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.*;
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
    public GraphDto<? extends ClassificationDto<? extends LongIdentifiable,? extends LongIdentifiable>> buildBandwidthGraph(Long providerRoleTypeId) {
        WorkTaskTypeClassificationGraph suitabilityBandwidthGraph = bandwidthGraphBuilder.getSuitabilityBandwidthGraph(providerRoleTypeId);
        List<BiPartiteNode<WorkTaskTypeBandwidthClassification, ProviderRoleSuitabilityClassification>> biPartiteNodes = new ArrayList<>(suitabilityBandwidthGraph.vertexSet());
        Map<WorkTaskTypeBandwidthClassification, DataNodeDto<ClassificationDto<WorkTaskTypeDto, ProviderRoleTypeDto>>> wttNodeMap = new HashMap<>();
        Map<ProviderRoleSuitabilityClassification, DataNodeDto<ClassificationDto<ProviderRoleDto, ProviderRoleTypeDto>>> partyNodeMap = new HashMap<>();

        for (int i = 0; i < biPartiteNodes.size(); i++) {
            BiPartiteNode<WorkTaskTypeBandwidthClassification, ProviderRoleSuitabilityClassification> node = biPartiteNodes.get(i);
            Long id = (long) i;
            if (node.isTypeA()) {
                WorkTaskTypeBandwidthClassification typeAReference = node.getTypeAReference();
                ClassificationDto<WorkTaskTypeDto, ProviderRoleTypeDto> workTaskTypeClassifDto = AbstractBandwidthClassification.convertToClassificationDto(
                        typeAReference,
                        WorkTaskType::convertToDto,
                        typeAReference.getClassificationReference(),
                        ProviderRoleType::convertToDto,
                        () -> id,
                        "workTaskType",
                        WorkTaskTypeDto.class
                );
                DataNodeDto<ClassificationDto<WorkTaskTypeDto, ProviderRoleTypeDto>> classificationDtoDataNodeDto = new DataNodeDto<>(
                        workTaskTypeClassifDto,
                        id,
                        0
                );
                wttNodeMap.put(typeAReference, classificationDtoDataNodeDto);
            } else {
                ProviderRoleSuitabilityClassification typeBReference = node.getTypeBReference();
                ClassificationDto<ProviderRoleDto, ProviderRoleTypeDto> providerRoleClassification = AbstractBandwidthClassification.convertToClassificationDto(
                        typeBReference,
                        (ref) -> ref.getProviderRoles().stream().filter(pr -> pr.getType().equals(typeBReference.getClassificationReference())).findAny().orElseThrow().convertToDto(),
                        typeBReference.getClassificationReference(),
                        ProviderRoleType::convertToDto,
                        () -> id,
                        "providerRole",
                        ProviderRoleDto.class
                );
                DataNodeDto<ClassificationDto<ProviderRoleDto, ProviderRoleTypeDto>> classificationDtoDataNodeDto = new DataNodeDto<>(
                        providerRoleClassification,
                        id,
                        1
                );
                partyNodeMap.put(typeBReference, classificationDtoDataNodeDto);
            }
        }
        List<ClosureDto> closureDtoList = new ArrayList<>();
        List<DefaultWeightedEdge> defaultWeightedEdges = new ArrayList<>(suitabilityBandwidthGraph.edgeSet());
        for (int i = 0; i < defaultWeightedEdges.size(); i++) {
            DefaultWeightedEdge defaultWeightedEdge = defaultWeightedEdges.get(i);
            BiPartiteNode<WorkTaskTypeBandwidthClassification, ProviderRoleSuitabilityClassification> edgeSource = suitabilityBandwidthGraph.getEdgeSource(defaultWeightedEdge);
            BiPartiteNode<WorkTaskTypeBandwidthClassification, ProviderRoleSuitabilityClassification> edgeTarget = suitabilityBandwidthGraph.getEdgeTarget(defaultWeightedEdge);
            DataNodeDto<ClassificationDto<WorkTaskTypeDto, ProviderRoleTypeDto>> sourceDataNodeDto = wttNodeMap.get(edgeSource.getTypeAReference());
            DataNodeDto<ClassificationDto<ProviderRoleDto, ProviderRoleTypeDto>> targetDtoDataNodeDto = partyNodeMap.get(edgeTarget.getTypeBReference());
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

        List<DataNodeDto<? extends ClassificationDto<? extends LongIdentifiable,ProviderRoleTypeDto>>> finalDtoList = new ArrayList<>();
        finalDtoList.addAll(wttNodeMap.values());
        finalDtoList.addAll(partyNodeMap.values());

        return new GraphDto<ClassificationDto<LongIdentifiable,LongIdentifiable>>(finalDtoList, closureDtoList);


    }

    public List<WorkTaskTypeProjection> generatePreparedBuild() {
        SchedulingWorkProjectSeriesCache schedulingWorkProjectSeriesCache = singletonBuildManager.mockBuild();
        Map<WorkTaskType, Integer> totalWorkTaskTypeVolumeMap = schedulingWorkProjectSeriesCache.getWorkProjectSeriesSet()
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
        return totalWorkTaskTypeVolumeMap.entrySet().stream().map(WorkTaskTypeProjection::extract).toList();
    }


}
