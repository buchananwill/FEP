package com.futuredyme.Scheduling.Build.Managers;

import com.futuredyme.Algorithms.HungarianAuction.Auction.Auction;
import com.futuredyme.Algorithms.QueueTree.BuildMetricExtractor;
import com.futuredyme.Algorithms.QueueTree.TaskQueueBuilder;
import com.futuredyme.Dto.ScheduleDto;
import com.futuredyme.Dto.ScheduleParametersDto;
import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Metrics.BuildMetric;
import com.futuredyme.Entities.Metrics.CycleBuildMetricExtractor;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Party.Organization.OrganizationRelationship;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Schedule.AutoBuildParameters;
import com.futuredyme.Entities.Schedule.Schedule;
import com.futuredyme.Entities.Scheduling.Series.ReportStatus;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeries;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.ResourceRequirementItem;
import com.futuredyme.Entities.Time.Cycle;
import com.futuredyme.EntityViews.Party.IndividualClassificationsOnProviderRoleSuitability;
import com.futuredyme.EntityViews.Party.RelevantProviderRoleSuitability;
import com.futuredyme.EntityViews.Party.RelevantProviderRoleSuitabilityRepository;
import com.futuredyme.EntityViews.TaskAreaPerWorkTaskType;
import com.futuredyme.EntityViews.TaskAreaPerWorkTaskTypeRepository;
import com.futuredyme.JGraphT.Graphs.ClassificationGraph;
import com.futuredyme.JGraphT.Graphs.WorkTaskTypeBandwidthGraphBuilder;
import com.futuredyme.Sandbox.ResourceFlowQueries.ResourceFlowQueryHandler;
import com.futuredyme.Scheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Scheduling.Build.Boxes.*;
import com.futuredyme.Scheduling.Build.Jank.ScheduleBuilderBean;
import com.futuredyme.Scheduling.Build.Process.ProcessBuild;
import com.futuredyme.Scheduling.Build.TaskBatchQueue.TaskForestQueueBuilder;
import com.futuredyme.Scheduling.Build.Tasks.AssignmentResolverConcrete;
import com.futuredyme.Scheduling.Build.TasksWithBoxes.AssignmentForestGrower;
import com.futuredyme.Scheduling.Build.TasksWithBoxes.TaskSourceBoxCache;
import com.futuredyme.Scheduling.Cache.SchedulingWorkProjectSeriesCache;
import com.futuredyme.Scheduling.Cache.WorkTaskTypeGraphBasedCache;
import com.futuredyme.Scheduling.ResourceFulfillment.SimpleWorkTaskSeriesResourceAssigner;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.CostFunctions.ResourceType;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkSchemaNodeTaskSource;
import com.futuredyme.ServiceLayers.Repositories.BuildMetricRepository;
import com.futuredyme.ServiceLayers.Repositories.IndividualClassificationsOnProviderRoleSuitabilityRepository;
import com.futuredyme.ServiceLayers.Repositories.ScheduleRepository;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.V2.Services.Party.Organization.OrganizationService;
import com.futuredyme.ServiceLayers.V2.Services.Time.CycleService;
import org.jetbrains.annotations.NotNull;
import org.jgrapht.graph.DefaultWeightedEdge;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;

@Component
@Scope("prototype")
public class ModularScheduleBuilder implements ScheduleBuilderBean {

    public static final String COLON_SEPARATOR = ":";
    private final ClassificationGraph<WorkTaskType, Party, Set<ResourceRequirementItem>, DefaultWeightedEdge> partySuitabilityBandwidthGraph;
    private final ClassificationGraph<WorkTaskType, Asset, Set<ResourceRequirementItem>, DefaultWeightedEdge> assetSuitabilityBandwidthGraph;
    private final BuildMetricExtractor<WorkProjectSeriesFactory, CycleWorkerGrouping, BuildMetric> metricExtractor;
    private final SchedulingWorkProjectSeriesCache workProjectSeriesCache;
    private final CycleService cycleService;
    private final TimetableQueryProducer timetableQueryProducer;
    private final OrganizationService organizationService;
    private final ScheduleRepository scheduleRepository;
    private final WorkAssignmentMapper workAssignmentMapper;
    private final IndividualClassificationsOnProviderRoleSuitabilityRepository individualClassificationsOnProviderRoleSuitabilityRepository;
    private final RelevantProviderRoleSuitabilityRepository relevantProviderRoleSuitabilityRepository;
    private final TaskAreaPerWorkTaskTypeRepository taskAreaPerWorkTaskTypeRepository;
    private TaskQueueBuilder<WorkProjectSeriesFactory, CycleWorkerGrouping> taskQueueBuilder;
    private AssignmentForestGrower assignmentForestGrower;
    private Cycle cycle;
    private Schedule schedule;
    private AssignmentResolverConcrete assignmentResolverConcrete;
    private PartyBoxCache partyBoxCache;
    private TaskSourceBoxCache taskBoxSourceCache;
    private final BuildMetricRepository buildMetricRepository;

    public ModularScheduleBuilder(CycleService cycleService, TimetableQueryProducer timetableQueryProducer, OrganizationService organizationService, WorkTaskTypeBandwidthGraphBuilder workTaskTypeBandwidthGraphBuilder,
                                  ScheduleRepository scheduleRepository, WorkAssignmentMapper workAssignmentMapper,
                                  BuildMetricRepository buildMetricRepository, IndividualClassificationsOnProviderRoleSuitabilityRepository individualClassificationsOnProviderRoleSuitabilityRepository, RelevantProviderRoleSuitabilityRepository relevantProviderRoleSuitabilityRepository, TaskAreaPerWorkTaskTypeRepository taskAreaPerWorkTaskTypeRepository) {
        this.cycleService = cycleService;
        this.timetableQueryProducer = timetableQueryProducer;
        this.organizationService = organizationService;
        partySuitabilityBandwidthGraph = workTaskTypeBandwidthGraphBuilder.getPartySuitabilityBandwidthGraph();
        assetSuitabilityBandwidthGraph = workTaskTypeBandwidthGraphBuilder.getAssetSuitabilityBandwidthGraph();
        this.workAssignmentMapper = workAssignmentMapper;
        workProjectSeriesCache = new WorkTaskTypeGraphBasedCache(partySuitabilityBandwidthGraph, assetSuitabilityBandwidthGraph, this::getAssetCapacity, this::getPartyCapacity);
        metricExtractor = new CycleBuildMetricExtractor();
        this.scheduleRepository = scheduleRepository;
        this.buildMetricRepository = buildMetricRepository;
        this.individualClassificationsOnProviderRoleSuitabilityRepository = individualClassificationsOnProviderRoleSuitabilityRepository;
        this.relevantProviderRoleSuitabilityRepository = relevantProviderRoleSuitabilityRepository;
        this.taskAreaPerWorkTaskTypeRepository = taskAreaPerWorkTaskTypeRepository;
    }

    private Integer getPartyCapacity(Party party, Set<ResourceRequirementItem> workTaskTypeResourceRequirements) {
        return getRoleCapacity(party::getProviderRole, providerRole -> providerRole.getMaximumAllocationPerCycle(cycle), workTaskTypeResourceRequirements, ResourceRequirementItem::getProviderRoleType);
    }

    private <RoleEntityType, RoleEntity> Integer getRoleCapacity(Function<RoleEntityType, Optional<RoleEntity>> roleEntityTypeOptionalFunction, Function<RoleEntity, Integer> roleEntityIntegerFunction, Set<ResourceRequirementItem> resourceRequirementItems, Function<ResourceRequirementItem, RoleEntityType> requirementToRoleTypeItem) {
        if (this.cycle == null) throw new IllegalStateException("Cannot calculate capacity before cycle is defined.");
        Integer sumOfMatchingRoleTypeCapacities = resourceRequirementItems.stream()
                .map(requirementToRoleTypeItem)
                .filter(Objects::nonNull)
                .map(roleEntityTypeOptionalFunction)
                .filter(Optional::isPresent)
                .map(Optional::get)
                .map(roleEntityIntegerFunction)
                .reduce(Integer::sum)
                .orElse(0);
        return Math.min(cycle.getCycleSubSpans().size(), sumOfMatchingRoleTypeCapacities);

    }

    private Integer getAssetCapacity(Asset asset, Set<ResourceRequirementItem> resourceRequirementItems) {
        return getRoleCapacity(asset::getAssetRole, assetRole -> assetRole.getMaximumAllocationPerCycle(cycle), resourceRequirementItems, ResourceRequirementItem::getAssetRoleType);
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

    @Override
    public @NotNull ClassificationGraph<WorkTaskType, Party, Set<ResourceRequirementItem>, DefaultWeightedEdge> getPartySuitabilityBandwidthGraph() {
        return partySuitabilityBandwidthGraph;
    }

    private void createTaskQueue(Long cycleId) {
        if (taskQueueBuilder != null) return;
        TaskSourceBoxCache taskBoxSourceCache = getTaskSourceBoxCache(cycleId);

        taskQueueBuilder = new TaskForestQueueBuilder(
                taskBoxSourceCache,
                getOwnerComparator()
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
        return cycle;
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
            fulfillWorkTaskSeries(schedule);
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
        workAssignmentMapper.assignWork(taskBoxSourceCache);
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

    private Comparator<Organization> getOwnerComparator() {
        Comparator<Organization> comparingTotalAllocation = getComparingTotalAllocationAsc();
        Comparator<Organization> mostDescendantsComparator = getMostDescendantsComparator();
        Comparator<Organization> rootComparator = getRootComparator(mostDescendantsComparator.thenComparing(comparingTotalAllocation));
        return (org1, org2) -> {
            if (org1.equals(org2)) return 0;
            else return rootComparator.compare(org1, org2);
        };

    }

    private @NotNull AssignmentResolverConcrete getAssignmentResolverConcrete(Cycle cycle) {

        if (assignmentResolverConcrete == null) {
            Map<ResourceType, ResourceFlowQueryHandler> queryHandlerMap = getResourceFlowQueryHandlerMap();
            assignmentResolverConcrete = new AssignmentResolverConcrete(
                    workProjectSeriesCache,
                    getSchedule(cycle),
                    timetableQueryProducer,
                    queryHandlerMap
            );
        }
        return assignmentResolverConcrete;
    }

    private @NotNull Map<ResourceType, ResourceFlowQueryHandler> getResourceFlowQueryHandlerMap() {
        List<Long> workTaskTypeIdList = MappingFunctions.listToOtherList(taskAreaPerWorkTaskTypeRepository.findAll(), TaskAreaPerWorkTaskType::getId);
        List<IndividualClassificationsOnProviderRoleSuitability> classifications = individualClassificationsOnProviderRoleSuitabilityRepository.findByWorkTaskTypeIdIn(workTaskTypeIdList);
        List<RelevantProviderRoleSuitability> suitabilities = relevantProviderRoleSuitabilityRepository.findByWorkTaskTypeIdIn(workTaskTypeIdList);
        return Map.of(ResourceType.PARTY, new PartySimpleCacheResourceQueryHandler(suitabilities, classifications));
    }

    private @NotNull PartyBoxCache getPartyBoxCache() {
        if (partyBoxCache == null) partyBoxCache = new HashMapPartyBoxCache(new BoxSupplier(new CycleDomainFactory(timetableQueryProducer.apply(cycle.getId()))));
        return partyBoxCache;
    }

    private AssignmentForestGrower getAssignmentForestGrower(PartyBoxCache partyBoxCache, AssignmentResolverConcrete assignmentResolverConcrete) {
        if (assignmentForestGrower == null) assignmentForestGrower = new AssignmentForestGrower(partyBoxCache, assignmentResolverConcrete);
        return assignmentForestGrower;
    }

    private Comparator<Organization> getRootComparator(Comparator<Organization> inGroupTieBreaker) {
        Comparator<Organization> comparingTotalAllocation = getComparingTotalAllocationAsc();
        return getRootBasedComparator(comparingTotalAllocation.reversed(), inGroupTieBreaker);
    }

    private Comparator<Organization> getComparingTotalAllocationAsc() {
        return Comparator.comparing(organization -> {
            NoOverlapDomainBox box = partyBoxCache.getBox(organization);
            List<WorkSchemaNodeTaskSource> taskSourceList = taskBoxSourceCache.getTaskSourceList(box);
            boolean seen = false;
            Integer acc = null;
            for (WorkSchemaNodeTaskSource workSchemaNodeTaskSource : taskSourceList) {
                Integer totalExpectedAllocationVolume = workSchemaNodeTaskSource.getTotalExpectedAllocationVolume();
                if (!seen) {
                    seen = true;
                    acc = totalExpectedAllocationVolume;
                } else {
                    acc = acc + totalExpectedAllocationVolume;
                }
            }
            return seen ? acc : 0;
        });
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

}
