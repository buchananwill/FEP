package com.futuredyme.Scheduling.Build.Managers;

import com.futuredyme.Algorithms.HungarianAuction.Auction.Auction;
import com.futuredyme.Algorithms.QueueTree.BuildMetricExtractor;
import com.futuredyme.Algorithms.QueueTree.TaskQueueBuilder;
import com.futuredyme.Dto.*;
import com.futuredyme.Dto.Generic.Secondary.WorkProjectSeriesSchemaDto;
import com.futuredyme.Dto.Generic.Tertiary.WorkSchemaNodeDto;
import com.futuredyme.Dto.ScheduleBom.ScheduleBom;
import com.futuredyme.Entities.Metrics.BuildMetric;
import com.futuredyme.Entities.Metrics.CycleBuildMetricExtractor;
import com.futuredyme.Entities.Scheduling.Series.Schema.StaticDeliveryAllocationItem;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.EntityViews.WorkSchemaNode.ParallelWpsNeededForCarouselOptionDto;
import com.futuredyme.Scheduling.Build.Boxes.BoxSupplier;
import com.futuredyme.Scheduling.Build.Boxes.CycleDomainFactory;
import com.futuredyme.Scheduling.Build.Boxes.HashMapOrganizationBoxCache;
import com.futuredyme.Scheduling.Build.Boxes.PartyBoxCache;
import com.futuredyme.Scheduling.Build.Jank.ScheduleBuilderBean;
import com.futuredyme.Scheduling.Build.Process.ProcessBuild;
import com.futuredyme.Scheduling.Build.TaskBatchQueue.TaskForestQueueBuilder;
import com.futuredyme.Scheduling.Build.Tasks.AssignmentResolver;
import com.futuredyme.Scheduling.Build.Tasks.AssignmentResolverEntity;
import com.futuredyme.Scheduling.Build.TasksWithBoxes.AssignmentForestGrower;
import com.futuredyme.Scheduling.Build.TasksWithBoxes.TaskSourceBoxCache;
import com.futuredyme.Scheduling.Cache.*;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.CostFunctions.CostFunctionCreator;
import com.futuredyme.Scheduling.TaskSources.CostFunctions.CostFunctionCreatorFactory;
import com.futuredyme.Scheduling.TaskSources.CostFunctions.CostFunctionFactory;
import com.futuredyme.Scheduling.TaskSources.CostFunctions.ResourceType;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import com.futuredyme.ServiceLayers.Repositories.StaticDeliveryAllocationItemRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkProjectSeriesSchemaRepository;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.V2.ResourceFlowQueries.ResourceFlowQueryHandler;
import com.futuredyme.ServiceLayers.V2.Services.ScheduleBom.ScheduleBomService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode.WorkSchemaNodeGraphService;
import org.jetbrains.annotations.NotNull;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

@Component
@Scope("prototype")
public class ModularScheduleBuilder implements ScheduleBuilderBean {

    private final BuildMetricExtractor<WorkProjectSeriesFactory, CycleWorkerGrouping, BuildMetric> metricExtractor;
    private final WorkTaskTypeClassificationBasedState workProjectSeriesCache;
    private final WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository;
    private final WorkSchemaNodeGraphService workSchemaNodeGraphService;
    private final StaticDeliveryAllocationItemRepository staticDeliveryAllocationItemRepository;
    private final ScheduleBomService scheduleBomService;
    private TaskQueueBuilder<WorkProjectSeriesFactory, CycleWorkerGrouping> taskQueueBuilder;
    private AssignmentForestGrower assignmentForestGrower;
    private AssignmentResolver<Supplier<Long>> assignmentResolverConcrete;
    private PartyBoxCache partyBoxCache;
    private TaskSourceBoxCache taskBoxSourceCache;

    public ModularScheduleBuilder(
            WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository,
            WorkSchemaNodeGraphService workSchemaNodeGraphService,
            StaticDeliveryAllocationItemRepository staticDeliveryAllocationItemRepository,
            ScheduleBomService scheduleBomService
    ) {

        workProjectSeriesCache = new WorkTaskTypeClassificationBasedState();
        metricExtractor = new CycleBuildMetricExtractor();
        this.workProjectSeriesSchemaRepository = workProjectSeriesSchemaRepository;
        this.workSchemaNodeGraphService = workSchemaNodeGraphService;
        this.staticDeliveryAllocationItemRepository = staticDeliveryAllocationItemRepository;
        this.scheduleBomService = scheduleBomService;
    }

    private void createTaskQueue(ScheduleDto scheduleDto, WorkTaskTypeClassificationBasedState typeClassificationBasedCache) {
        if (taskQueueBuilder != null) return;
        TaskSourceBoxCache taskBoxSourceCache = getTaskSourceBoxCache(scheduleDto, typeClassificationBasedCache);

        taskQueueBuilder = new TaskForestQueueBuilder(
                taskBoxSourceCache,
                typeClassificationBasedCache.getScheduleBom(),
                typeClassificationBasedCache::getStateChunked,
                partyBoxCache
        );

    }

    private TaskSourceBoxCache getTaskSourceBoxCache(ScheduleDto scheduleDto, WorkTaskTypeClassificationBasedState typeClassificationBasedCache) {
        if (taskBoxSourceCache == null) {
            AssignmentResolver<Supplier<Long>> assignmentResolverConcrete = getAssignmentResolver(scheduleDto, typeClassificationBasedCache);
            PartyBoxCache partyBoxCache = getPartyBoxCache(typeClassificationBasedCache.getScheduleBom());
            AssignmentForestGrower assignmentForestGrower = getAssignmentForestGrower(partyBoxCache, assignmentResolverConcrete);
            taskBoxSourceCache = assignmentForestGrower.getTaskSourceBoxCache();
            assignmentForestGrower.growForest(typeClassificationBasedCache.getScheduleBom());
        }
        return taskBoxSourceCache;
    }


    private WorkTaskTypeClassificationBasedState initializeLiveState(ScheduleDto scheduleDto) {
        ScheduleBom scheduleBom = scheduleBomService.getScheduleBom(scheduleDto.cycleId());
        workProjectSeriesCache.initializeLiveState(scheduleBom);
        return workProjectSeriesCache;
    }




    @Override
//    @Transactional
    public void completeScheduling(ScheduleDto scheduleDto) {
        WorkTaskTypeClassificationBasedState workTaskTypeClassificationBasedState = initializeLiveState(scheduleDto);
        createTaskQueue(scheduleDto, workTaskTypeClassificationBasedState);
        ProcessBuild processBuild = new ProcessBuild(taskQueueBuilder, metricExtractor);
        AutoBuildParametersDto autoBuildParametersDto = scheduleDto.autoBuildParameters();
        boolean isSuccess = processBuild.doBuild(autoBuildParametersDto.multiUndoIncrement(), autoBuildParametersDto.multiStepUndoTimeoutMs()) == Auction.AuctionState.SUCCESS;
        if (autoBuildParametersDto.saveBuild()) {
            saveSchedule(isSuccess);
        }
        if (!isSuccess || autoBuildParametersDto.forceSaveMetrics()) {
            saveMetrics();
        }
    }

    private void saveMetrics() {

    }

    private void saveSchedule(boolean success) {

    }


    private @NotNull AssignmentResolver<Supplier<Long>> getAssignmentResolver(ScheduleDto scheduleDto, WorkTaskTypeClassificationBasedState typeClassificationBasedCache) {

        if (assignmentResolverConcrete == null) {
            Map<ResourceType, ResourceFlowQueryHandler> queryHandlerMap = getResourceFlowQueryHandlerMap(typeClassificationBasedCache);
            Map<Long, ParallelWpsNeededForCarouselOptionDto> carouselOptionDtoMap = typeClassificationBasedCache.getScheduleBom().getWorkPlanData().getWorkSchemaNodeIdToCarouselOptionDataMap();
            TimetableQuery timetableQuery = new TimetableQuery(typeClassificationBasedCache.getScheduleBom().getCycleData().getCycleSubspanGroupIndexDtos());
            Map<Long, WorkProjectSeriesSchemaDto> schemaDtoMap = MappingFunctions.mapIdsToEntities(workProjectSeriesSchemaRepository.findAll().stream().map(WorkProjectSeriesSchema::convertToDto).collect(Collectors.toList()));
            Map<Long, GenericNestedDto<WorkSchemaNodeDto>> genericNestedDtoMap = workSchemaNodeGraphService.getNestedEntityTreeList().stream()
                    .collect(Collectors.toMap(
                            dto -> dto.data().getId(),
                            Function.identity()
                    ));
            Map<Long, List<StaticDeliveryAllocationItemDto>> workProjectSeriesSchemaIdToStaticAllocationMap = staticDeliveryAllocationItemRepository.findByStaticDeliveryAllocation_Cycle_IdAndStaticDeliveryAllocation_DeliveryAllocation_WorkProjectSeriesSchema_IdIn(scheduleDto.cycleId(), schemaDtoMap.keySet())
                    .stream().map(StaticDeliveryAllocationItem::convertToDto).collect(Collectors.groupingBy(
                            StaticDeliveryAllocationItemDto::getWorkProjectSeriesSchemaId

                    ));
            SchedulingContext schedulingContext = new SchedulingData(workProjectSeriesCache, timetableQuery, queryHandlerMap, carouselOptionDtoMap, schemaDtoMap);
            assignmentResolverConcrete = new AssignmentResolverEntity(
                    genericNestedDtoMap,
                    schedulingContext,
                    new CostFunctionFactory(schedulingContext, getCreators(scheduleDto)),
                    workProjectSeriesSchemaIdToStaticAllocationMap
            );
        }
        return assignmentResolverConcrete;
    }

    private List<CostFunctionCreator> getCreators(ScheduleDto scheduleDto) {
        return getCreators(scheduleDto.costParameters().stream().map(CostParameterDto::name).toList());
    }

    private @NotNull Map<ResourceType, ResourceFlowQueryHandler> getResourceFlowQueryHandlerMap(WorkTaskTypeClassificationBasedState typeClassificationBasedCache) {

        ScheduleBuildConstraintsCache providerConstraintsCache = typeClassificationBasedCache.getScheduleBom().getProviderRoleData();
        ScheduleBuildConstraintsCache assetConstraintsCache = typeClassificationBasedCache.getScheduleBom().getAssetRoleData();

        return Map.of(
                ResourceType.PARTY, new SimpleCacheResourceQueryHandler<>(providerConstraintsCache), //new GraphModifyingQueryHandler(typeClassificationBasedCache.getScheduleBom(), ResourceType.PARTY),
                ResourceType.ASSET, new SimpleCacheResourceQueryHandler<>(assetConstraintsCache)
        );
    }

    private @NotNull PartyBoxCache getPartyBoxCache(ScheduleBom scheduleBom) {
        if (partyBoxCache == null) partyBoxCache = new HashMapOrganizationBoxCache(new BoxSupplier(new CycleDomainFactory(new TimetableQuery(scheduleBom.getCycleData().getCycleSubspanGroupIndexDtos()))));
        return partyBoxCache;
    }

    private AssignmentForestGrower getAssignmentForestGrower(PartyBoxCache partyBoxCache, AssignmentResolver<Supplier<Long>> assignmentResolverConcrete) {
        if (assignmentForestGrower == null) assignmentForestGrower = new AssignmentForestGrower(partyBoxCache, assignmentResolverConcrete);
        return assignmentForestGrower;
    }

    private List<CostFunctionCreator> getCreators(List<String> costFunctionKeys) {
        CostFunctionCreatorFactory costFunctionCreatorFactory = new CostFunctionCreatorFactory();
        return costFunctionCreatorFactory.create(costFunctionKeys);
    }
}
