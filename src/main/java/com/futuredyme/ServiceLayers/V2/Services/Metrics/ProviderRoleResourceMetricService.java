package com.futuredyme.ServiceLayers.V2.Services.Metrics;

import com.futuredyme.Algorithms.HungarianAuction.Auction.Auction;
import com.futuredyme.Algorithms.QueueTree.PreComputedQueueProcessor;
import com.futuredyme.Dto.Bespoke.Nivo.NivoNetwork;
import com.futuredyme.Dto.Generic.Secondary.BuildMetricDto;
import com.futuredyme.Dto.Generic.Secondary.QueueTreeNodeDto;
import com.futuredyme.Dto.Generic.Tertiary.CycleSubspanDto;
import com.futuredyme.Entities.Calendar.Schedule;
import com.futuredyme.Entities.Metrics.BuildMetric;
import com.futuredyme.Entities.Metrics.CycleBuildMetricExtractor;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanJoin;
import com.futuredyme.LibrarySolvingIdeas.JGraphT.Graphs.BiPartiteGraph;
import com.futuredyme.LibrarySolvingIdeas.JGraphT.Graphs.WorkTaskTypeClassificationGraph;
import com.futuredyme.LibrarySolvingIdeas.JGraphT.Graphs.WorkTaskTypeProviderBandwidthGraphBuilder;
import com.futuredyme.Scheduling.Build.Managers.SingletonBuildManager;
import com.futuredyme.Scheduling.Cache.TimetableQuery;
import com.futuredyme.Scheduling.Cache.WorkTaskTypeGraphBasedCache;
import com.futuredyme.Scheduling.DataAnalysis.ProviderRoleSuitabilityClassification;
import com.futuredyme.Scheduling.DataAnalysis.WorkTaskTypeBandwidthClassification;
import com.futuredyme.Scheduling.ResourceTestSchedule.ResourceTestQueueBuilder;
import com.futuredyme.Scheduling.WorkSchemaNodeFactory.CycleWorkerGrouping;
import com.futuredyme.Scheduling.WorkSchemaNodeFactory.WorkProjectSeriesFactory;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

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

    @Transactional()
    public BuildMetricDto performProviderRoleTestBuild(Long cycleId) {
        Schedule schedule = getNewSchedule();
        TimetableQuery timetableQuery = getTimetableQuery(cycleId);

        ResourceTestQueueBuilder resourceTestQueueBuilder = new ResourceTestQueueBuilder(
                workProjectionService,
                workProjectSeriesSchemaService,
                timetableQuery,
                new WorkTaskTypeGraphBasedCache(new WorkTaskTypeClassificationGraph()), // TODO: UN-BREAK THIS!! (Give it a real graph)
                schedule,
                providerRoleSuitabilityService,
                providerRoleAvailabilityService
                );
        CycleBuildMetricExtractor cycleBuildMetricExtractor = new CycleBuildMetricExtractor();


        PreComputedQueueProcessor<WorkProjectSeriesFactory, CycleWorkerGrouping, BuildMetric> queueProcessor = new PreComputedQueueProcessor<>(resourceTestQueueBuilder, cycleBuildMetricExtractor);
        Auction.AuctionState auctionState = queueProcessor.processTaskBatchQueue(5, 600_000);
        BuildMetric buildMetric = cycleBuildMetricExtractor.getBuildMetric();
        logger.info(buildMetric.toString());

        return new BuildMetricDto(
                buildMetric.getId(),
                auctionState.name(),
                buildMetric.getTotalAllocationLoops(),
                Optional.ofNullable(buildMetric.getSchedule()).map(Schedule::getId).orElse(null),
                buildMetric.getQueueTreeNodes().stream().map(QueueTreeNodeDto::extract).toList()
        );
    }

    private static @NotNull Schedule getNewSchedule() {
        return new Schedule(LocalDateTime.now());
    }

    public void buildSchedule() {
        singletonBuildManager.doBuild();
    }

    private @NotNull TimetableQuery getTimetableQuery(Long cycleId) {
        List<CycleSubspan> entitiesFromDtoExampleList = cycleSubspanService.getEntitiesFromDtoExampleList(List.of(new CycleSubspanDto(null, null, cycleId, null, null)));
        List<CycleSubspanJoin> cycleSubspanJoins = entitiesFromDtoExampleList.stream().map(CycleSubspan::getCycleSubspanJoins)
                .flatMap(List::stream)
                .distinct()
                .toList();

        return new TimetableQuery(cycleSubspanJoins);
    }

    @Transactional
    public NivoNetwork buildBandwidthGraph(Long providerRoleTypeId) {
        BiPartiteGraph<WorkTaskTypeBandwidthClassification, ProviderRoleSuitabilityClassification, DefaultWeightedEdge> suitabilityBandwidthGraph = bandwidthGraphBuilder.getSuitabilityBandwidthGraph(providerRoleTypeId);
        return NivoNetwork.fromBipartiteGraph(suitabilityBandwidthGraph, (wttClass -> String.format("WorkTaskTypeClassification: %s", wttClass.hashCode())), (providerClass -> String.format("ProviderClassification: %s", providerClass.hashCode())));
    }


}
