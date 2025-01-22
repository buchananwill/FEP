package com.futuredyme.ServiceLayers.V2.Services;

import com.futuredyme.Dto.Generic.Graph.DataNodeDto;
import com.futuredyme.Dto.ScheduleBom.OrganizationWorkPlanDto;
import com.futuredyme.Dto.ScheduleDto;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Schedule.Schedule;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProject;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectAssignment;
import com.futuredyme.Entities.Scheduling.Series.ScheduleStatus;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkSchema;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Scheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Scheduling.Build.Boxes.PartyBoxCache;
import com.futuredyme.Scheduling.Build.TasksWithBoxes.TaskSourceBoxCache;
import com.futuredyme.Scheduling.Cache.SchedulingContext;
import com.futuredyme.Scheduling.TaskSources.Factories.FactoryToAllocationExtractor;
import com.futuredyme.Scheduling.TaskSources.Factories.FactoryToEntityMapper;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkSchemaNodeTaskSource;
import com.futuredyme.ServiceLayers.Repositories.*;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class SchedulingPostProcessor {

    private final ScheduleRepository scheduleRepository;
    private final WorkSchemaRepository workSchemaRepository;
    private final WorkProjectSeriesRepository workProjectSeriesRepository;
    private final OrganizationRepository organizationRepository;
    private final WorkSchemaNodeRepository workSchemaNodeRepository;
    private final WorkProjectSeriesAssignmentRepository workProjectSeriesAssignmentRepository;

    public SchedulingPostProcessor(ScheduleRepository scheduleRepository, WorkSchemaRepository workSchemaRepository,
                                   WorkProjectSeriesRepository workProjectSeriesRepository, OrganizationRepository organizationRepository, WorkSchemaNodeRepository workSchemaNodeRepository,
                                   WorkProjectSeriesAssignmentRepository workProjectSeriesAssignmentRepository) {
        this.scheduleRepository = scheduleRepository;
        this.workProjectSeriesRepository = workProjectSeriesRepository;
        this.workSchemaRepository = workSchemaRepository;
        this.organizationRepository = organizationRepository;
        this.workSchemaNodeRepository = workSchemaNodeRepository;
        this.workProjectSeriesAssignmentRepository = workProjectSeriesAssignmentRepository;
    }

    @Transactional
    public void processTerminatedScheduleAttempt(SchedulingContext schedulingContext, ScheduleDto scheduleDto) {
        Schedule schedule = getSchedule(scheduleDto);
        updateScheduleStatus(schedulingContext, schedule);
        Map<WorkProjectSeriesFactory, WorkProject> factoryWorkProjectSeriesMap = convertFactoriesToEntitiesAndSave(schedulingContext, schedule);
        assignWorkProjectsToOrganizations(factoryWorkProjectSeriesMap, schedulingContext);
    }

    private void assignWorkProjectsToOrganizations(Map<WorkProjectSeriesFactory, WorkProject> factoryWorkProjectSeriesMap, SchedulingContext schedulingContext) {
        PartyBoxCache partyBoxCache = schedulingContext.getPartyBoxCache();
        TaskSourceBoxCache taskSourceBoxCache = schedulingContext.getTaskSourceBoxCache();
        List<OrganizationWorkPlanDto> organizationsDtos = schedulingContext.getScheduleBom().getWorkPlanData().getOrganizationDtoGraphDto()
                .nodes()
                .stream().map(DataNodeDto::data).toList();

        Map<Long, WorkSchemaNode> idToWorkSchemaNodeMap = MappingFunctions.mapIdsToEntities(workSchemaNodeRepository.findAllById((MappingFunctions.getIds(schedulingContext.getScheduleBom().getWorkPlanData().getAllWorkSchemaNodes()))));

        Map<Long, Organization> idToOrganizationMap = MappingFunctions.mapIdsToEntities(organizationRepository.findAllById(MappingFunctions.getIds(organizationsDtos)));

        List<WorkProjectAssignment> list = organizationsDtos.stream()
                .flatMap(orgDto -> {
                    NoOverlapDomainBox box = partyBoxCache.getBox(orgDto);
                    List<WorkSchemaNodeTaskSource> taskSourceList = taskSourceBoxCache.getTaskSourceList(box);
                    Organization organization = idToOrganizationMap.get(orgDto.getId());
                    return taskSourceList.stream()
                            .map(WorkSchemaNodeTaskSource::getNodeLinks)
                            .flatMap(Collection::stream)
                            .map(factory -> {
                                WorkProject workProject = factoryWorkProjectSeriesMap.get(factory);
                                WorkSchemaNode workSchemaNode = idToWorkSchemaNodeMap.get(factory.getWorkSchemaNode().getId());
                                return new WorkProjectAssignment(workProject, organization, workSchemaNode);
                            });
                })
                .toList();

        workProjectSeriesAssignmentRepository.saveAllAndFlush(list);
    }

    private static void updateScheduleStatus(SchedulingContext schedulingContext, Schedule schedule) {
        if (schedulingContext.succeeded()) {
            schedule.setStatus(ScheduleStatus.PASS);
        } else {
            schedule.setStatus(ScheduleStatus.FAIL);
        }
    }

    private Map<WorkProjectSeriesFactory, WorkProject> convertFactoriesToEntitiesAndSave(SchedulingContext schedulingContext, Schedule schedule) {
        Function<WorkProjectSeriesFactory, WorkProject> entityMapper = getFactoryToEntityMapper(schedule, schedulingContext);


        Map<WorkProjectSeriesFactory, WorkProject> workProjectSeriesMap = schedulingContext.getSchedulingLiveState()
                .getFactories()
                .stream()
                .collect(Collectors.toMap(
                        Function.identity(),
                        entityMapper
                ));

        workProjectSeriesRepository.saveAllAndFlush(workProjectSeriesMap.values());

        FactoryToAllocationExtractor factoryToAllocationExtractor = getFactoryToAllocationExtractor(schedule);

        workProjectSeriesMap.forEach(factoryToAllocationExtractor);

        return workProjectSeriesMap;
    }

    private FactoryToAllocationExtractor getFactoryToAllocationExtractor(Schedule schedule) {
        return new FactoryToAllocationExtractor(schedule);
    }

    private Function<WorkProjectSeriesFactory, WorkProject> getFactoryToEntityMapper(Schedule schedule, SchedulingContext schedulingContext) {
        Map<Long, WorkSchema> workSchemaMap = MappingFunctions.mapIdsToEntities(workSchemaRepository.findAllById(schedulingContext.getWorkSchemaIdSet()));
        return new FactoryToEntityMapper(schedule, workSchemaMap);
    }

    private @NotNull Schedule getSchedule(ScheduleDto scheduleDto) {
        return scheduleRepository.findById(scheduleDto.getId()).orElseThrow();
    }
}
