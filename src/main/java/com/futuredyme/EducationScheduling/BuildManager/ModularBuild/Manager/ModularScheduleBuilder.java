package com.futuredyme.EducationScheduling.BuildManager.ModularBuild.Manager;

import com.futuredyme.Algorithms.HungarianAuction.Auction.Auction;
import com.futuredyme.Algorithms.QueueTree.BuildMetricExtractor;
import com.futuredyme.Algorithms.QueueTree.TaskQueueBuilder;
import com.futuredyme.Dto.Generic.Primary.CycleDto;
import com.futuredyme.EducationScheduling.BuildManager.ModularBuild.Boxes.BoxSupplier;
import com.futuredyme.EducationScheduling.BuildManager.ModularBuild.Boxes.HashMapPartyBoxCache;
import com.futuredyme.EducationScheduling.BuildManager.ModularBuild.Boxes.PartyBoxCache;
import com.futuredyme.EducationScheduling.BuildManager.ModularBuild.Boxes.TimetableQueryProducer;
import com.futuredyme.EducationScheduling.BuildManager.ModularBuild.Process.ProcessBuild;
import com.futuredyme.EducationScheduling.BuildManager.ModularBuild.TaskBatchQueue.TaskForestQueueBuilder;
import com.futuredyme.EducationScheduling.BuildManager.ModularBuild.Tasks.AssignmentResolverConcrete;
import com.futuredyme.EducationScheduling.BuildManager.ModularBuild.TasksWithBoxes.AssignmentForestGrower;
import com.futuredyme.EducationScheduling.BuildManager.ModularBuild.TasksWithBoxes.TaskSourceBoxCache;
import com.futuredyme.EducationScheduling.BuildManager.ScheduleBuilderBean;
import com.futuredyme.EducationScheduling.BuildManager.WorkTaskTypeBandwidthLimitSource;
import com.futuredyme.EducationScheduling.Cycle.CycleDomainFactory;
import com.futuredyme.EducationScheduling.Cycle.CycleWorkerGrouping;
import com.futuredyme.EducationScheduling.Cycle.WorkProjectSeriesCache;
import com.futuredyme.EducationScheduling.Cycle.WorkProjectSeriesFactory;
import com.futuredyme.Entities.Calendar.Schedule;
import com.futuredyme.Entities.Metrics.BuildMetric;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSchemaNodeAssignment;
import com.futuredyme.Entities.Time.Cycle;
import com.futuredyme.ServiceLayers.V2.Services.Party.Organization.OrganizationService;
import com.futuredyme.ServiceLayers.V2.Services.Time.CycleService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkSchemaNodeAssignmentService;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

@Component
public class ModularScheduleBuilder implements ScheduleBuilderBean {

    public static final String COLON_SEPARATOR = ":";
    private ProcessBuild processBuild;
    private TaskQueueBuilder<WorkProjectSeriesFactory, CycleWorkerGrouping> taskQueueBuilder;
    private BuildMetricExtractor<WorkProjectSeriesFactory, CycleWorkerGrouping, BuildMetric> metricExtractor;
    private WorkTaskTypeBandwidthLimitSource bandwidthLimitSource;
    private TaskSourceBoxCache taskBoxSourceCache;
    private AssignmentForestGrower assignmentForestGrower;
    private final WorkProjectSeriesCache workProjectSeriesCache;
    private final CycleService cycleService;
    private final TimetableQueryProducer timetableQueryProducer;
    private final WorkSchemaNodeAssignmentService workSchemaNodeAssignmentService;
    private Schedule schedule;
    private PartyBoxCache partyBoxCache;
    private final OrganizationService organizationService;


    public ModularScheduleBuilder(CycleService cycleService, TimetableQueryProducer timetableQueryProducer, WorkSchemaNodeAssignmentService workSchemaNodeAssignmentService, OrganizationService organizationService) {
        this.cycleService = cycleService;
        this.timetableQueryProducer = timetableQueryProducer;
        this.workSchemaNodeAssignmentService = workSchemaNodeAssignmentService;
        this.organizationService = organizationService;
        workProjectSeriesCache = new WorkProjectSeriesCache();
    }


    private void createTaskQueue() {
        Cycle cycle = hackToUseTheFirstAvailableCycle();
        AssignmentResolverConcrete assignmentResolverConcrete = new AssignmentResolverConcrete(
                workProjectSeriesCache,
                schedule,
                timetableQueryProducer,
                bandwidthLimitSource
        );
        schedule = new Schedule(cycle);
        partyBoxCache = new HashMapPartyBoxCache(new BoxSupplier(new CycleDomainFactory(timetableQueryProducer.apply(cycle.getId()))));
        assignmentForestGrower = new AssignmentForestGrower(partyBoxCache, assignmentResolverConcrete);
        List<Organization> rootOrganizations = organizationService.findRootOrganizations();
        rootOrganizations.stream()
                .map(Organization::getWorkSchemaNodeAssignment)
                .filter(Objects::nonNull)
                .forEach(assignmentForestGrower::growForest);

        taskQueueBuilder = new TaskForestQueueBuilder(
                this.taskBoxSourceCache,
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
        Organization localRoot1 = organization1.getClosureManager().findLocalRoot();
        Organization localRoot2 = organization2.getClosureManager().findLocalRoot();
        // Currently comparing on extracting the year number from the name.
        String name1 = localRoot1.getName();
        String name2 = localRoot2.getName();
        if (name1.contains(COLON_SEPARATOR) && name2.contains(COLON_SEPARATOR)) {
            String substring1 = name1.substring(0, name1.indexOf(COLON_SEPARATOR));
            String substring2 = name1.substring(0, name2.indexOf(COLON_SEPARATOR));
            int i1 = getParseInt(substring1);
            int i2 = getParseInt(substring2);
            if (i1 > 0 && i2 > 0) return i2 - i1;
        }
        // Fallback for mis-formatted names.
        return name1.compareTo(name2);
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
        processBuild = new ProcessBuild(taskQueueBuilder, metricExtractor);
        return processBuild.doBuild(5, 60_000) == Auction.AuctionState.SUCCESS;
    }

    @Override
    public void setWorkProjectSeriesSchemaBandwidthLimitSource(WorkTaskTypeBandwidthLimitSource workTaskTypeBandwidthLimitSource) {
        this.bandwidthLimitSource = workTaskTypeBandwidthLimitSource;
    }
}
