package com.futuredyme.Scheduling.Build.Managers;

import com.futuredyme.Algorithms.HungarianAuction.Auction.Auction;
import com.futuredyme.Algorithms.QueueTree.BuildMetricExtractor;
import com.futuredyme.Algorithms.QueueTree.TaskQueueBuilder;
import com.futuredyme.DataStructures.AuctionHouseStateShort;
import com.futuredyme.Dto.Generic.Secondary.WorkProjectSeriesSchemaDto;
import com.futuredyme.Dto.Generic.Tertiary.WorkSchemaNodeDto;
import com.futuredyme.Dto.GenericNestedDto;
import com.futuredyme.Dto.ScheduleDto;
import com.futuredyme.Dto.ScheduleParametersDto;
import com.futuredyme.Dto.StaticDeliveryAllocationItemDto;
import com.futuredyme.Dto.mapping.ParallelWpsNeededForCarouselOptionMapper;
import com.futuredyme.Dto.mapping.StaticDeliveryAllocationItemMapper;
import com.futuredyme.Dto.mapping.WorkProjectSeriesSchemaMapper;
import com.futuredyme.Dto.mapping.WorkTaskTypeAreaIndexMapper;
import com.futuredyme.Entities.Metrics.BuildMetric;
import com.futuredyme.Entities.Metrics.CycleBuildMetricExtractor;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Party.Organization.OrganizationRelationship;
import com.futuredyme.Entities.Roles.Asset.AssetRole;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Schedule.AutoBuildParameters;
import com.futuredyme.Entities.Schedule.CostParameter;
import com.futuredyme.Entities.Schedule.Schedule;
import com.futuredyme.Entities.Scheduling.Series.ReportStatus;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeries;
import com.futuredyme.Entities.Scheduling.Work.Type.ResourceClassificationType;
import com.futuredyme.Entities.Time.Cycle;
import com.futuredyme.EntityViews.Party.OrganizationLeafTotalAllocationFeasibility;
import com.futuredyme.EntityViews.WorkSchemaNode.ParallelWpsNeededForCarouselOptionDto;
import com.futuredyme.EntityViews.WorkSchemaNode.ParallelWpsNeededForCarouselOptionRepository;
import com.futuredyme.EntityViews.WorkTaskTypeAreaIndexDto;
import com.futuredyme.EntityViews.WorkTaskTypeAreaIndexRepository;
import com.futuredyme.EntityViews.time.CycleSubspanIndexDto;
import com.futuredyme.EntityViews.time.CycleSubspanIndexMapper;
import com.futuredyme.EntityViews.time.CycleSubspanIndexRepository;
import com.futuredyme.Scheduling.Cache.*;
import com.futuredyme.EntityViews.TaskAreaPerWorkTaskType;
import com.futuredyme.Scheduling.TaskSources.CostFunctions.CostFunctionCreator;
import com.futuredyme.Scheduling.TaskSources.CostFunctions.CostFunctionCreatorFactory;
import com.futuredyme.Scheduling.TaskSources.CostFunctions.CostFunctionFactory;
import com.futuredyme.ServiceLayers.Repositories.*;
import com.futuredyme.ServiceLayers.V2.ResourceFlowQueries.ResourceFlowQueryHandler;
import com.futuredyme.Scheduling.Build.Boxes.*;
import com.futuredyme.Scheduling.Build.Jank.ScheduleBuilderBean;
import com.futuredyme.Scheduling.Build.Process.ProcessBuild;
import com.futuredyme.Scheduling.Build.TaskBatchQueue.TaskForestQueueBuilder;
import com.futuredyme.Scheduling.Build.Tasks.AssignmentResolverConcrete;
import com.futuredyme.Scheduling.Build.TasksWithBoxes.AssignmentForestGrower;
import com.futuredyme.Scheduling.Build.TasksWithBoxes.TaskSourceBoxCache;
import com.futuredyme.Scheduling.ResourceFulfillment.SimpleWorkTaskSeriesResourceAssigner;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.CostFunctions.ResourceType;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.V2.Services.Party.Organization.OrganizationService;
import com.futuredyme.ServiceLayers.V2.Services.Schedules.ScheduleConstraintService;
import com.futuredyme.ServiceLayers.V2.Services.Time.CycleService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.StaticDeliveryAllocationItemService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode.WorkSchemaNodeGraphService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNode.WorkSchemaNodeService;
import org.jetbrains.annotations.NotNull;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@Scope("prototype")
public class ModularScheduleBuilder implements ScheduleBuilderBean {

    public static final String COLON_SEPARATOR = ":";
    private final BuildMetricExtractor<WorkProjectSeriesFactory, CycleWorkerGrouping, BuildMetric> metricExtractor;
    private final WorkTaskTypeClassificationBasedCache workProjectSeriesCache;
    private final CycleService cycleService;
    private final TimetableQueryProducer timetableQueryProducer;
    private final OrganizationService organizationService;
    private final ScheduleRepository scheduleRepository;
    private final WorkAssignmentMapper workAssignmentMapper;
    private final TaskAreaPerWorkTaskTypeRepository taskAreaPerWorkTaskTypeRepository;
    private final OrganizationLeafTotalAllocationFeasibilityRepository organizationLeafTotalAllocationFeasibilityRepository;
    private final ScheduleConstraintService scheduleConstraintService;
    private final WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository;
    private final WorkSchemaNodeGraphService workSchemaNodeGraphService;
    private final StaticDeliveryAllocationItemRepository staticDeliveryAllocationItemRepository;
    private TaskQueueBuilder<WorkProjectSeriesFactory, CycleWorkerGrouping> taskQueueBuilder;
    private AssignmentForestGrower assignmentForestGrower;
    private Cycle cycle;
    private Schedule schedule;
    private AssignmentResolverConcrete assignmentResolverConcrete;
    private PartyBoxCache partyBoxCache;
    private TaskSourceBoxCache taskBoxSourceCache;
    private final BuildMetricRepository buildMetricRepository;
    private final WorkTaskTypeAreaIndexRepository workTaskTypeAreaIndexRepository;
    private final WorkTaskTypeAreaIndexMapper workTaskTypeAreaIndexMapper;
    private final CycleSubspanIndexRepository cycleSubspanIndexRepository;
    private final CycleSubspanIndexMapper cycleSubspanIndexMapper;
    private final ParallelWpsNeededForCarouselOptionRepository parallelWpsNeededForCarouselOptionRepository;
    private final ParallelWpsNeededForCarouselOptionMapper parallelWpsNeededForCarouselOptionMapper;
    private final WorkProjectSeriesSchemaMapper workProjectSeriesSchemaMapper;
    private final StaticDeliveryAllocationItemMapper staticDeliveryAllocationItemMapper;

    public ModularScheduleBuilder(
            CycleService cycleService,
            TimetableQueryProducer timetableQueryProducer,
            OrganizationService organizationService,
            ScheduleRepository scheduleRepository,
            WorkAssignmentMapper workAssignmentMapper,
            BuildMetricRepository buildMetricRepository,
            TaskAreaPerWorkTaskTypeRepository taskAreaPerWorkTaskTypeRepository,
            OrganizationLeafTotalAllocationFeasibilityRepository organizationLeafTotalAllocationFeasibilityRepository,
            ScheduleConstraintService scheduleConstraintService, WorkSchemaNodeRepository workSchemaNodeRepository, WorkTaskTypeRepository workTaskTypeRepository,
            WorkTaskTypeAreaIndexRepository workTaskTypeAreaIndexRepository,
            WorkTaskTypeAreaIndexMapper workTaskTypeAreaIndexMapper,
            CycleSubspanIndexRepository cycleSubspanIndexRepository,
            CycleSubspanIndexMapper cycleSubspanIndexMapper,
            ParallelWpsNeededForCarouselOptionRepository parallelWpsNeededForCarouselOptionRepository,
            ParallelWpsNeededForCarouselOptionMapper parallelWpsNeededForCarouselOptionMapper, WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository,
            WorkProjectSeriesSchemaMapper workProjectSeriesSchemaMapper, WorkSchemaNodeService workSchemaNodeService, WorkSchemaNodeGraphService workSchemaNodeGraphService, StaticDeliveryAllocationItemService staticDeliveryAllocationItemService, StaticDeliveryAllocationItemRepository staticDeliveryAllocationItemRepository,
            StaticDeliveryAllocationItemMapper staticDeliveryAllocationItemMapper) {
        this.cycleService = cycleService;
        this.timetableQueryProducer = timetableQueryProducer;
        this.organizationService = organizationService;
        this.workAssignmentMapper = workAssignmentMapper;

        workProjectSeriesCache = new WorkTaskTypeClassificationBasedCache();
        metricExtractor = new CycleBuildMetricExtractor();
        this.scheduleRepository = scheduleRepository;
        this.buildMetricRepository = buildMetricRepository;
        this.taskAreaPerWorkTaskTypeRepository = taskAreaPerWorkTaskTypeRepository;
        this.organizationLeafTotalAllocationFeasibilityRepository = organizationLeafTotalAllocationFeasibilityRepository;
        this.scheduleConstraintService = scheduleConstraintService;
        this.workTaskTypeAreaIndexRepository = workTaskTypeAreaIndexRepository;
        this.workTaskTypeAreaIndexMapper = workTaskTypeAreaIndexMapper;
        this.cycleSubspanIndexRepository = cycleSubspanIndexRepository;
        this.cycleSubspanIndexMapper = cycleSubspanIndexMapper;
        this.parallelWpsNeededForCarouselOptionRepository = parallelWpsNeededForCarouselOptionRepository;
        this.parallelWpsNeededForCarouselOptionMapper = parallelWpsNeededForCarouselOptionMapper;
        this.workProjectSeriesSchemaRepository = workProjectSeriesSchemaRepository;
        this.workProjectSeriesSchemaMapper = workProjectSeriesSchemaMapper;
        this.workSchemaNodeGraphService = workSchemaNodeGraphService;
        this.staticDeliveryAllocationItemRepository = staticDeliveryAllocationItemRepository;
        this.staticDeliveryAllocationItemMapper = staticDeliveryAllocationItemMapper;
    }

    public static Comparator<Organization> getOrganizationNameComparator() {
        return ModularScheduleBuilder::compareBoxNames;
    }

    private static int compareBoxNames(Organization organization1, Organization organization2) {
        Comparator<String> initialIntOrOtherwiseAlphabetical = getStringComparator();
        Organization localRoot1 = organization1.getClosureManager().findLocalRoot();
        Organization localRoot2 = organization2.getClosureManager().findLocalRoot();
        // Currently comparing on extracting the year number from the name.
        String name1 = localRoot1.getName();
        String name2 = localRoot2.getName();
        return initialIntOrOtherwiseAlphabetical.compare(name1, name2);
    }

    public static @NotNull Comparator<String> getStringComparator() {
        return (string1, string2) -> {
        if (string1.contains(COLON_SEPARATOR) && string2.contains(COLON_SEPARATOR)) {
            String substring1 = string1.substring(0, string1.indexOf(COLON_SEPARATOR));
            String substring2 = string2.substring(0, string2.indexOf(COLON_SEPARATOR));
            int i1 = getParseInt(substring1);
            int i2 = getParseInt(substring2);
            if (i1 > 0 && i2 > 0) return i2 - i1;
        }
        // Fallback for mis-formatted strings.
        return string1.compareTo(string2);
        };
    }

    private static int getParseInt(String substring1) {
        try {
            return Integer.parseInt(substring1);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private void createTaskQueue(Long cycleId) {
        if (taskQueueBuilder != null) return;
        TaskSourceBoxCache taskBoxSourceCache = getTaskSourceBoxCache(cycleId);

        taskQueueBuilder = new TaskForestQueueBuilder(
                taskBoxSourceCache,
                getOwnerComparator(cycleId),
                workProjectSeriesCache::getStateChunked,
                partyBoxCache
        );

    }

    @Override
    public TaskSourceBoxCache getTaskSourceBoxCache(Long cycleId) {
        if (taskBoxSourceCache == null) {
            Cycle cycle = getCycle(cycleId);
            AssignmentResolverConcrete assignmentResolverConcrete = getAssignmentResolverConcrete(cycle);
            PartyBoxCache partyBoxCache = getPartyBoxCache();
            AssignmentForestGrower assignmentForestGrower = getAssignmentForestGrower(partyBoxCache, assignmentResolverConcrete);
            taskBoxSourceCache = assignmentForestGrower.getTaskSourceBoxCache();
            List<Organization> rootOrganizations = organizationService.findRootOrganizations();
            rootOrganizations.stream()
                    .map(Organization::getWorkSchemaNodeAssignment)
                    .filter(Objects::nonNull)
                    .forEach(assignmentForestGrower::growForest);
        }
        return taskBoxSourceCache;
    }

    private Cycle getCycle(Long cycleId) {
        if (this.cycle == null || !this.cycle.getId().equals(cycleId)) this.cycle = cycleService.getEntityById(cycleId);
        initializeLiveState();
        initializeLiveStateForIndividualWorkTaskTypes();
        return cycle;
    }

    private void initializeLiveStateForIndividualWorkTaskTypes() {
        List<WorkTaskTypeAreaIndexDto> workTaskTypeAreaIndexDtos = workTaskTypeAreaIndexRepository.findAll().stream().map(workTaskTypeAreaIndexMapper::toDto).collect(Collectors.toList());
        List<CycleSubspanIndexDto> cycleSubspanIndexDtoList = cycleSubspanIndexRepository.findByCycleId(cycle.getId()).stream().map(cycleSubspanIndexMapper::toDto).collect(Collectors.toList());
        workProjectSeriesCache.setLiveStateForIndividualWorkTaskTypes(workTaskTypeAreaIndexDtos, cycleSubspanIndexDtoList);
    }

    private void initializeLiveState() {
        int taskTypeByAssetClassificationCount = workTaskTypeAreaIndexRepository.findMaxAssetClassificationId();
        int taskTypesByPartyClassificationCount = workTaskTypeAreaIndexRepository.findMaxProviderClassificationId();
        int count = Math.min(taskTypeByAssetClassificationCount, taskTypesByPartyClassificationCount);
        ResourceClassificationType classificationType = taskTypeByAssetClassificationCount == count ? ResourceClassificationType.ASSET : ResourceClassificationType.PARTY;
        if (count > 0xFFFFL) throw new IllegalArgumentException("Task type count exceeded permitted amount.");
        int size = cycle.getCycleSubSpans().size();
        if (size > 0xFFFFL) throw new IllegalArgumentException("CycleSubspan count exceeded permitted amount.");
        workProjectSeriesCache.setLiveStateForClassification(new AuctionHouseStateShort((short) size,(short) count), classificationType);
    }

    @Override
    @Transactional
    public Schedule initializeSchedule(Long cycleId, ScheduleParametersDto autoBuildParametersDto) {
        return initializeScheduleForBuild(cycleId, autoBuildParametersDto);
    }

    @Override
    @Transactional
    public void completeScheduling(ScheduleDto scheduleDto) {
        schedule = scheduleRepository.findById(scheduleDto.getId()).orElseGet(() -> getSchedule(getCycle(scheduleDto.cycleId())));
        createTaskQueue(schedule.getCycle().getId());
        ProcessBuild processBuild = new ProcessBuild(taskQueueBuilder, metricExtractor);
        boolean isSuccess = processBuild.doBuild(schedule.getMultiUndoIncrement(), schedule.getMultiUndoTimeoutMs()) == Auction.AuctionState.SUCCESS;
        if (schedule.saveBuild()) {
            saveSchedule(isSuccess);
//            fulfillWorkTaskSeries(schedule);
        }
        if (!isSuccess || schedule.forceSaveMetrics()) {
            BuildMetric buildMetric = metricExtractor.getBuildMetric();
            buildMetric.setSchedule(schedule);
            buildMetricRepository.saveAndFlush(buildMetric);
        }
    }

    private void fulfillWorkTaskSeries(Schedule schedule) {
        List<WorkTaskSeries> workTaskSeries = schedule.getWorkTaskSeries();
        SimpleWorkTaskSeriesResourceAssigner simpleWorkTaskSeriesResourceAssigner = new SimpleWorkTaskSeriesResourceAssigner();
        simpleWorkTaskSeriesResourceAssigner.assignFulfillments(new HashSet<>(workTaskSeries));
    }

    private void saveSchedule(boolean success) {
        workAssignmentMapper.assignWork(taskBoxSourceCache, partyBoxCache);
        schedule.setStatus(success ? ReportStatus.PASS : ReportStatus.FAIL);
        scheduleRepository.saveAndFlush(this.schedule);
    }

    private Schedule initializeScheduleForBuild(Long cycleId, ScheduleParametersDto scheduleParametersDto) {
        Cycle cycle = getCycle(cycleId);
        Schedule schedule = getSchedule(cycle);
        schedule.setAutoBuildParameters(new AutoBuildParameters(scheduleParametersDto.autoBuildParametersDto()));
        schedule.addCostParameters(scheduleParametersDto.costParameters());
        return scheduleRepository.saveAndFlush(schedule);
    }

    private Comparator<Organization> getOwnerComparator(Long cycleId) {
        Comparator<Organization> comparingTotalAllocation = getComparingTotalAllocationAsc(cycleId);
        Comparator<Organization> mostDescendantsComparator = getMostDescendantsComparator();
        Comparator<Organization> rootComparator = getRootComparator(mostDescendantsComparator.thenComparing(comparingTotalAllocation), cycleId);
        return (org1, org2) -> {
            if (org1.equals(org2)) return 0;
            else return rootComparator.compare(org1, org2);
        };

    }

    private @NotNull AssignmentResolverConcrete getAssignmentResolverConcrete(Cycle cycle) {

        if (assignmentResolverConcrete == null) {
            Map<ResourceType, ResourceFlowQueryHandler> queryHandlerMap = getResourceFlowQueryHandlerMap();
            Map<Long, ParallelWpsNeededForCarouselOptionDto> carouselOptionDtoMap = MappingFunctions.mapIdsToEntities(parallelWpsNeededForCarouselOptionRepository.findAll().stream().map(parallelWpsNeededForCarouselOptionMapper::toDto).collect(Collectors.toList()));
            TimetableQuery timetableQuery = timetableQueryProducer.apply(schedule.getCycle().getId());
            Map<Long, WorkProjectSeriesSchemaDto> schemaDtoMap = MappingFunctions.mapIdsToEntities(workProjectSeriesSchemaRepository.findAll().stream().map(workProjectSeriesSchemaMapper::toDto).collect(Collectors.toList()));
            Map<Long, GenericNestedDto<WorkSchemaNodeDto>> genericNestedDtoMap = workSchemaNodeGraphService.getNestedEntityTreeList().stream()
                    .collect(Collectors.toMap(
                            dto -> dto.data().getId(),
                            Function.identity()
                    ));
            Map<Long, List<StaticDeliveryAllocationItemDto>> workProjectSeriesSchemaIdToStaticAllocationMap = staticDeliveryAllocationItemRepository.findByStaticDeliveryAllocation_Cycle_IdAndStaticDeliveryAllocation_DeliveryAllocation_WorkProjectSeriesSchema_IdIn(cycle.getId(), schemaDtoMap.keySet())
                    .stream().map(staticDeliveryAllocationItemMapper::toDto).collect(Collectors.groupingBy(
                            StaticDeliveryAllocationItemDto::getWorkProjectSeriesSchemaId

                    ));
            AllocationContext allocationContext = new AllocationData(workProjectSeriesCache, timetableQuery, queryHandlerMap, carouselOptionDtoMap, schemaDtoMap);
            assignmentResolverConcrete = new AssignmentResolverConcrete(
                    genericNestedDtoMap,
                    allocationContext,
                    new CostFunctionFactory(allocationContext, getCreators(cycle)),
                    workProjectSeriesSchemaIdToStaticAllocationMap
            );
        }
        return assignmentResolverConcrete;
    }

    private List<CostFunctionCreator> getCreators(Cycle cycle) {
        return getCreators(getSchedule(cycle).getCostParameters().stream().sorted(Comparator.comparing(CostParameter::getPosition)).map(CostParameter::getName).toList());
    }

    private @NotNull Map<ResourceType, ResourceFlowQueryHandler> getResourceFlowQueryHandlerMap() {
        List<Long> workTaskTypeIdList = MappingFunctions.listToOtherList(taskAreaPerWorkTaskTypeRepository.findAll(), TaskAreaPerWorkTaskType::getId);
        ScheduleBuildConstraintsCache<ProviderRole> providerConstraintsCache = scheduleConstraintService.getProviderConstraintsCache(workTaskTypeIdList);
        ScheduleBuildConstraintsCache<AssetRole> assetConstraintsCache = scheduleConstraintService.getAssetConstraintsCache(workTaskTypeIdList);

        return Map.of(
                ResourceType.PARTY, new SimpleCacheResourceQueryHandler<>(providerConstraintsCache),
                ResourceType.ASSET, new SimpleCacheResourceQueryHandler<>(assetConstraintsCache)
        );
    }

    private @NotNull PartyBoxCache getPartyBoxCache() {
        if (partyBoxCache == null) partyBoxCache = new HashMapOrganizationBoxCache(new BoxSupplier(new CycleDomainFactory(timetableQueryProducer.apply(cycle.getId()))));
        return partyBoxCache;
    }

    private AssignmentForestGrower getAssignmentForestGrower(PartyBoxCache partyBoxCache, AssignmentResolverConcrete assignmentResolverConcrete) {
        if (assignmentForestGrower == null) assignmentForestGrower = new AssignmentForestGrower(partyBoxCache, assignmentResolverConcrete);
        return assignmentForestGrower;
    }

    private Comparator<Organization> getRootComparator(Comparator<Organization> inGroupTieBreaker, Long cycleId) {
        Comparator<Organization> comparingTotalAllocation = getComparingTotalAllocationAsc(cycleId);
        return getRootBasedComparator(comparingTotalAllocation.reversed(), inGroupTieBreaker);
    }

    private Comparator<Organization> getComparingTotalAllocationAsc(Long cycleId) {
        Map<Long, OrganizationLeafTotalAllocationFeasibility> allocationFeasibilityMap = organizationLeafTotalAllocationFeasibilityRepository.findById_CycleId(cycleId).stream().collect(Collectors.toMap(feasibility -> feasibility.getId().getOrganizationId(), f -> f));

        return Comparator.comparing(organization ->
                Optional.ofNullable(allocationFeasibilityMap.get(organization.getId()))
                .map(OrganizationLeafTotalAllocationFeasibility::getResidualCycleSubspanCount)
                .orElse(Integer.MAX_VALUE));
    }

    public static Comparator<Organization> getMostDescendantsComparator() {
        Comparator<Organization> comparing = Comparator.comparing(organization -> organization.getClosuresAsParent().size());
        return comparing.reversed();
    }

    private @NotNull Schedule getSchedule(Cycle cycle) {
        if (this.schedule == null) this.schedule = new Schedule(cycle);
        return schedule;
    }

    public static Comparator<Organization> getRootBasedComparator(Comparator<Organization> startingWith, Comparator<Organization> inGroupTieBreaker) {
        Comparator<Organization> mostDescendantsComparator = getMostDescendantsComparator();
        Comparator<Organization> nameComparator = ModularScheduleBuilder::compareBoxNames;
        return (org1, org2) -> {
            Organization parent1 = org1.getClosuresAsChild().stream().max(Comparator.comparing(OrganizationRelationship::getDepth))
                    .map(OrganizationRelationship::getParent)
                    .orElseThrow();
            Organization parent2 = org2.getClosuresAsChild().stream().max(Comparator.comparing(OrganizationRelationship::getDepth))
                    .map(OrganizationRelationship::getParent)
                    .orElseThrow();
            if (parent1.equals(parent2)) return inGroupTieBreaker.compare(org1, org2);
            return  startingWith
                    .thenComparing(mostDescendantsComparator)
                    .thenComparing(nameComparator)
                    .thenComparing(Organization::hashCode)
                    .compare(parent1, parent2);
        };
    }

    @Override
    public SchedulingWorkProjectSeriesCache getSchedulingCache() {
        return workProjectSeriesCache;
    }

    private List<CostFunctionCreator> getCreators(List<String> costFunctionKeys1) {
        CostFunctionCreatorFactory costFunctionCreatorFactory = new CostFunctionCreatorFactory();
        return costFunctionCreatorFactory.create(costFunctionKeys1);
    }
}
