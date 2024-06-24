package com.futuredyme.ServiceLayers.V2.Services.Metrics;

import com.futuredyme.Dto.Bespoke.Nivo.NivoNetwork;
import com.futuredyme.Dto.DataSummaries.WorkTaskTypeProjection;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Series.Schema.DeliveryAllocation;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.LibrarySolvingIdeas.JGraphT.Graphs.BiPartiteGraph;
import com.futuredyme.LibrarySolvingIdeas.JGraphT.Graphs.WorkTaskTypeProviderBandwidthGraphBuilder;
import com.futuredyme.Scheduling.Build.Managers.SingletonBuildManager;
import com.futuredyme.Scheduling.Cache.SchedulingWorkProjectSeriesCache;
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

import java.util.List;
import java.util.Map;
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
    public NivoNetwork buildBandwidthGraph(Long providerRoleTypeId) {
        BiPartiteGraph<WorkTaskTypeBandwidthClassification, ProviderRoleSuitabilityClassification, DefaultWeightedEdge> suitabilityBandwidthGraph = bandwidthGraphBuilder.getSuitabilityBandwidthGraph(providerRoleTypeId);
        return NivoNetwork.fromBipartiteGraph(suitabilityBandwidthGraph, (wttClass -> String.format("WorkTaskTypeClassification: %s", wttClass.hashCode())), (providerClass -> String.format("ProviderClassification: %s", providerClass.hashCode())));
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
