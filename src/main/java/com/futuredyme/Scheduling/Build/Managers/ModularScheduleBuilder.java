package com.futuredyme.Scheduling.Build.Managers;

import com.futuredyme.Algorithms.HungarianAuction.Auction.Auction;
import com.futuredyme.Algorithms.QueueTree.BuildMetricExtractor;
import com.futuredyme.Algorithms.QueueTree.TaskQueueBuilder;
import com.futuredyme.Dto.Generic.Primary.CycleDto;
import com.futuredyme.Entities.Calendar.Schedule;
import com.futuredyme.Entities.Metrics.BuildMetric;
import com.futuredyme.Entities.Metrics.CycleBuildMetricExtractor;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Time.Cycle;
import com.futuredyme.LibrarySolvingIdeas.JGraphT.Graphs.WorkTaskTypeClassificationGraph;
import com.futuredyme.LibrarySolvingIdeas.JGraphT.Graphs.WorkTaskTypeProviderBandwidthGraphBuilder;
import com.futuredyme.Scheduling.Build.Boxes.*;
import com.futuredyme.Scheduling.Build.Jank.ScheduleBuilderBean;
import com.futuredyme.Scheduling.Build.Jank.WorkTaskTypeBandwidthLimitSource;
import com.futuredyme.Scheduling.Build.Process.ProcessBuild;
import com.futuredyme.Scheduling.Build.TaskBatchQueue.TaskForestQueueBuilder;
import com.futuredyme.Scheduling.Build.Tasks.AssignmentResolverConcrete;
import com.futuredyme.Scheduling.Build.TasksWithBoxes.AssignmentForestGrower;
import com.futuredyme.Scheduling.Build.TasksWithBoxes.TaskSourceBoxCache;
import com.futuredyme.Scheduling.Cache.SchedulingWorkProjectSeriesCache;
import com.futuredyme.Scheduling.Cache.WorkTaskTypeGraphBasedCache;
import com.futuredyme.Scheduling.WorkSchemaNodeFactory.CycleWorkerGrouping;
import com.futuredyme.Scheduling.WorkSchemaNodeFactory.WorkProjectSeriesFactory;
import com.futuredyme.ServiceLayers.V2.Services.Party.Organization.OrganizationService;
import com.futuredyme.ServiceLayers.V2.Services.Time.CycleService;
import org.jetbrains.annotations.NotNull;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Component
@Scope("prototype")
public class ModularScheduleBuilder implements ScheduleBuilderBean {

    public static final String COLON_SEPARATOR = ":";
    public static final long PROVIDER_ROLE_TYPE_ID = 1L; // TODO make this dynamic!!
    private TaskQueueBuilder<WorkProjectSeriesFactory, CycleWorkerGrouping> taskQueueBuilder;
    private final BuildMetricExtractor<WorkProjectSeriesFactory, CycleWorkerGrouping, BuildMetric> metricExtractor;
    private WorkTaskTypeBandwidthLimitSource bandwidthLimitSource;
    private final SchedulingWorkProjectSeriesCache workProjectSeriesCache;
    private final CycleService cycleService;
    private final TimetableQueryProducer timetableQueryProducer;
    private final OrganizationService organizationService;
    private final WorkTaskTypeProviderBandwidthGraphBuilder workTaskTypeProviderBandwidthGraphBuilder;


    public ModularScheduleBuilder(CycleService cycleService, TimetableQueryProducer timetableQueryProducer, OrganizationService organizationService, WorkTaskTypeProviderBandwidthGraphBuilder workTaskTypeProviderBandwidthGraphBuilder) {
        this.cycleService = cycleService;
        this.timetableQueryProducer = timetableQueryProducer;
        this.organizationService = organizationService;
        this.workTaskTypeProviderBandwidthGraphBuilder = workTaskTypeProviderBandwidthGraphBuilder;
        WorkTaskTypeClassificationGraph suitabilityBandwidthGraph = workTaskTypeProviderBandwidthGraphBuilder.getSuitabilityBandwidthGraph(PROVIDER_ROLE_TYPE_ID);
        workProjectSeriesCache = new WorkTaskTypeGraphBasedCache(suitabilityBandwidthGraph);
        metricExtractor = new CycleBuildMetricExtractor();
    }


    private void createTaskQueue() {
        Cycle cycle = hackToUseTheFirstAvailableCycle();
        Schedule schedule = new Schedule(cycle);
        AssignmentResolverConcrete assignmentResolverConcrete = new AssignmentResolverConcrete(
                workProjectSeriesCache,
                schedule,
                timetableQueryProducer,
                bandwidthLimitSource
        );
        PartyBoxCache partyBoxCache = new HashMapPartyBoxCache(new BoxSupplier(new CycleDomainFactory(timetableQueryProducer.apply(cycle.getId()))));
        AssignmentForestGrower assignmentForestGrower = new AssignmentForestGrower(partyBoxCache, assignmentResolverConcrete);
        TaskSourceBoxCache taskBoxSourceCache = assignmentForestGrower.getTaskSourceBoxCache();
        List<Organization> rootOrganizations = organizationService.findRootOrganizations();
        rootOrganizations.stream()
                .map(Organization::getWorkSchemaNodeAssignment)
                .filter(Objects::nonNull)
                .forEach(assignmentForestGrower::growForest);

        taskQueueBuilder = new TaskForestQueueBuilder(
                taskBoxSourceCache,
                this::compareBoxRoots
        );

    }

    private Cycle hackToUseTheFirstAvailableCycle() {
        List<CycleDto> dtoList = cycleService.getDtoList();
        if (dtoList.isEmpty()) throw new IllegalStateException("Cannot build without a cycle");
        Long id = dtoList.get(0).getId();
        return cycleService.getEntityById(id);
    }

    private int compareBoxRoots(Organization organization1, Organization organization2) {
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
    public Boolean buildTimetableFromDatabase() {
        createTaskQueue();
        ProcessBuild processBuild = new ProcessBuild(taskQueueBuilder, metricExtractor);
        return processBuild.doBuild(5, 60_000) == Auction.AuctionState.SUCCESS;
    }

    @Override
    public void setWorkProjectSeriesSchemaBandwidthLimitSource(WorkTaskTypeBandwidthLimitSource workTaskTypeBandwidthLimitSource) {
        this.bandwidthLimitSource = workTaskTypeBandwidthLimitSource;
    }

    @Override
    public SchedulingWorkProjectSeriesCache getSchedulingCache() {
        return workProjectSeriesCache;
    }
}
