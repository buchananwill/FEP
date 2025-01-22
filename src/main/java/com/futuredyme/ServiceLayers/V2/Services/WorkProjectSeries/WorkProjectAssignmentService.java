package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeries;

import com.futuredyme.Dto.CycleSubspansWithIndexAndDayOrdinalDto;
import com.futuredyme.Dto.DataSummaries.GenericTableRecord;
import com.futuredyme.Dto.DataSummaries.GenericTableRow;
import com.futuredyme.Dto.EventSource;
import com.futuredyme.Dto.Generic.Primary.KnowledgeDomainDto;
import com.futuredyme.Dto.Generic.Secondary.OrganizationDto;
import com.futuredyme.Dto.Generic.WorkProjectAssignmentDto;
import com.futuredyme.Dto.Generic.WorkProjectDto;
import com.futuredyme.Dto.Outlook.EventSourceOutlook;
import com.futuredyme.Dto.WorkTaskEventDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Schedule.Schedule;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProject;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectAssignment;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTask;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTypeAttributes.KnowledgeDomain;
import com.futuredyme.EntityViews.time.CycleSubspansWithIndexAndDayOrdinal;
import com.futuredyme.ServiceLayers.Repositories.CycleSubspansWithIndexAndDayOrdinalRepository;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.Repositories.WorkProjectSeriesAssignmentRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkTaskSeriesRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class WorkProjectAssignmentService extends AbstractBaseService<WorkProjectAssignment, WorkProjectAssignmentDto> {

    private final WorkProjectSeriesAssignmentRepository workProjectSeriesAssignmentRepository;
    private final WorkTaskSeriesRepository workTaskSeriesRepository;
    private final CycleSubspansWithIndexAndDayOrdinalRepository cycleSubspansWithIndexAndDayOrdinalRepository;

    public WorkProjectAssignmentService(WorkProjectSeriesAssignmentRepository workProjectSeriesAssignmentRepository,
                                        WorkTaskSeriesRepository workTaskSeriesRepository,
                                        CycleSubspansWithIndexAndDayOrdinalRepository cycleSubspansWithIndexAndDayOrdinalRepository) {
        this.workProjectSeriesAssignmentRepository = workProjectSeriesAssignmentRepository;
        this.workTaskSeriesRepository = workTaskSeriesRepository;
        this.cycleSubspansWithIndexAndDayOrdinalRepository = cycleSubspansWithIndexAndDayOrdinalRepository;
    }

    @Override
    protected Function<WorkProjectAssignmentDto, WorkProjectAssignment> getEntityCreationFunction() {
        return null;
    }

    @Override
    protected PatchFromDto<WorkProjectAssignment, WorkProjectAssignmentDto> getPatchingFunction() {
        return null;
    }

    @Override
    protected JpaRepository<WorkProjectAssignment, Long> getRepository() {
        return workProjectSeriesAssignmentRepository;
    }

    @Override
    protected JpaSpecificationExecutor<WorkProjectAssignment> getSpecificationExecutor() {
        return workProjectSeriesAssignmentRepository;
    }

    @Override
    protected Specification<WorkProjectAssignment> createSpecFromDto(WorkProjectAssignmentDto workProjectAssignmentDto) {
        Long scheduleId = Optional.ofNullable(workProjectAssignmentDto).map(
                WorkProjectAssignmentDto::workProjectSeries
        ).map(WorkProjectDto::scheduleId).orElse(null);
        return SpecificationUtils.createSpecification(root -> root.get("workProjectSeries").get("schedule").get("id"), scheduleId);
    }

    @Transactional(readOnly = true)
    public GenericTableRecord<GenericTableRow<?>, CycleSubspansWithIndexAndDayOrdinalDto, WorkProjectAssignmentDto, String, Long, Long, Long> getAssignmentTable(Long scheduleId) {
        // OPTION A
        //  1. Fetch WorkProjectSeriesAssignments WITHOUT THE COLLECTION DETAILS.
        //  2. Fetch all the WorkTaskSeries in a follow-up query, with a graph to include CSGs and CS ids.
        //  3. Use the CS IDs to map against the separately fetched CycleSubspansWithIndexAndDayOrdinalDtos.
        //  4. Convert from leaf DTOs upwards and package inside the containers.

        // OPTION B
        //  1. Create an entirely new view on WorkTaskSeries that pulls in the higher tiers of data
        //  2. Fetch from this view and extrude into the relevant containers.
        List<WorkProjectAssignment> assignmentsForThisSchedule = workProjectSeriesAssignmentRepository.findByWorkProjectSeries_Schedule_Id(scheduleId);


        Map<Long, WorkProjectAssignmentDto> assignmentIdToDtoMap = assignmentsForThisSchedule.stream()
                .collect(Collectors.toMap(
                        WorkProjectAssignment::getId,
                        WorkProjectAssignment::convertToDto
                ));
        Schedule schedule = assignmentsForThisSchedule.stream().findFirst().orElseThrow().getWorkProjectSeries().getSchedule();
        Long cycleId = schedule.getCycle().getId();
        List<CycleSubspansWithIndexAndDayOrdinal> cycleSubspansWithIndexAndDayOrdinals = cycleSubspansWithIndexAndDayOrdinalRepository.findByCycleId(cycleId);
        List<CycleSubspansWithIndexAndDayOrdinalDto> cycleSubspansWithIndexAndDayOrdinalDtos = cycleSubspansWithIndexAndDayOrdinals
                .stream()
                .sorted(Comparator.comparing(CycleSubspansWithIndexAndDayOrdinal::getCycleSubspanIndex))
                .map(CycleSubspansWithIndexAndDayOrdinal::convertToDto)
                .toList();

        Map<Organization, List<WorkProjectAssignment>> organizationListMap = assignmentsForThisSchedule.stream().collect(Collectors.groupingBy(WorkProjectAssignment::getOrganization));
        Map<Long, Map<Long,List<Long>>> organizationIdToLongOneIsCycleSubspanLongTwoIsAssignment = new HashMap<>();
        for (Map.Entry<Organization, List<WorkProjectAssignment>> organizationListEntry : organizationListMap.entrySet()) {
            Map<WorkTask, WorkProjectAssignment> taskToAssignmentMap = new HashMap<>();
            Map<Long, List<WorkTask>> cycleSubspanIdToTaskMap = new HashMap<>();
            for (WorkProjectAssignment workProjectAssignment : organizationListEntry.getValue()) {
                workProjectAssignment.getWorkProjectSeries().getWorkTaskSeriesSetView().forEach(task -> taskToAssignmentMap.put(task, workProjectAssignment));
            }
            for (WorkTask workTask : taskToAssignmentMap.keySet()) {
                workTask.getCycleSubspans().forEach(tCycleSubspan -> cycleSubspanIdToTaskMap.computeIfAbsent(tCycleSubspan.getId(), k-> new ArrayList<>()).add(workTask));
            }
            Map<Long, List<Long>> longLongMap = organizationIdToLongOneIsCycleSubspanLongTwoIsAssignment.computeIfAbsent(organizationListEntry.getKey().getId(), k -> new HashMap<>());
            for (CycleSubspansWithIndexAndDayOrdinalDto cycleSubSpan : cycleSubspansWithIndexAndDayOrdinalDtos) {
                Optional.ofNullable(cycleSubspanIdToTaskMap.get(cycleSubSpan.getId()))
                        .map(List::stream)
                        .ifPresent(stream -> stream.map(taskToAssignmentMap::get)
                            .map(WorkProjectAssignment::getId)
                            .forEach(assId -> longLongMap.computeIfAbsent(cycleSubSpan.getId(), k -> new ArrayList<>()).add(assId))
                        );
            }
        }



        // TODO : reinstate sorting using the ScheduleBom from this build.

        List<Organization> organizations = new ArrayList<>(organizationListMap.keySet());

        List<OrganizationDto> organizationDtoList = organizations.stream().map(Organization::convertToDto).sorted(Comparator.comparing(OrganizationDto::getName)).toList();

        Map<String, Map<Long, Long>> rowIdToColumnIdToCellIdMap = new HashMap<>();
        List<GenericTableRow<?>> tableRowList = new ArrayList<>();
        for (OrganizationDto organizationDto : organizationDtoList) {
            Map<Long, List<Long>> listOfAssignmentsAtThisCycleSubspan = organizationIdToLongOneIsCycleSubspanLongTwoIsAssignment.get(organizationDto.getId());
            if (listOfAssignmentsAtThisCycleSubspan != null) {
                boolean hasOverlaps = listOfAssignmentsAtThisCycleSubspan.values().stream().anyMatch(list -> list.size() > 1);

                // CASE FOR WHEN ORGANIZATION HAS MAXIMUM OF 1 WORK PROJECT SERIES PER CYCLE SUBSPAN
                if (!hasOverlaps) {
                    GenericTableRow<OrganizationDto> organizationDtoGenericTableRow = new GenericTableRow<>(GenericTableRow.createId(organizationDto, Organization.PASCAL_CASE), organizationDto, Organization.PASCAL_CASE);
                    tableRowList.add(organizationDtoGenericTableRow);
                    Map<Long, Long> columnIdToCellIdMap = rowIdToColumnIdToCellIdMap.computeIfAbsent(organizationDtoGenericTableRow.id(), k -> new HashMap<>());
                    listOfAssignmentsAtThisCycleSubspan.forEach((key, value) -> {
                        if (!value.isEmpty()) {
                            columnIdToCellIdMap.put(key, value.get(0));
                        }
                    });
                }
                // CASE FOR WHEN THE ORGANIZATION HAS OVERLAPPING I.E. SYNCHRONIZED WORK PROJECT PROJECT SERIES
                else {
                    int maxRowsNeeded = listOfAssignmentsAtThisCycleSubspan.values().stream().mapToInt(List::size).max().orElse(0);
                    List<GenericTableRow<OrganizationDto>> subRowList = new ArrayList<>();
                    for (int i = 0; i < maxRowsNeeded; i++) {
                        subRowList.add(new GenericTableRow<>(GenericTableRow.createIdWithSuffix(organizationDto, Organization.PASCAL_CASE, i), organizationDto, Organization.PASCAL_CASE));
                    }
                    Map<String, List<Long>> subRowCycleSubspanIdList = new HashMap<>();
                    listOfAssignmentsAtThisCycleSubspan.forEach((cycleSubspanId, assignmentIdList) -> {
                        for (int i = 0, assignmentIdListSize = assignmentIdList.size(); i < assignmentIdListSize; i++) {
                            Long assignmentId = assignmentIdList.get(i);
                            WorkProjectAssignmentDto workProjectAssignmentDto = assignmentIdToDtoMap.get(assignmentId);
                            GenericTableRow<OrganizationDto> genericTableRow = subRowList.get(i);
                            subRowCycleSubspanIdList.computeIfAbsent(genericTableRow.id(), k -> new ArrayList<>()).add(cycleSubspanId);
                            Map<Long, Long> longLongMap = rowIdToColumnIdToCellIdMap.computeIfAbsent(genericTableRow.id(), k -> new HashMap<>());
                            longLongMap.put(cycleSubspanId, workProjectAssignmentDto.getId());

                        }
                    });
                    tableRowList.addAll(subRowList);

                }

            }

        }


        return new GenericTableRecord<>(
                tableRowList,
                cycleSubspansWithIndexAndDayOrdinalDtos,
                rowIdToColumnIdToCellIdMap,
                assignmentIdToDtoMap
        );
    }

    public List<WorkTaskEventDto> getWorkTaskSeriesAsEvents(Long scheduleId) {
        List<WorkProjectAssignment> byWorkProjectSeriesScheduleId = workProjectSeriesAssignmentRepository.findByWorkProjectSeries_Schedule_Id(scheduleId);
        return byWorkProjectSeriesScheduleId.stream()
                .map(WorkProjectAssignment::getWorkProjectSeries)
                .map(WorkProject::getWorkTaskSeriesSetView)
                .flatMap(Collection::stream)
                .map(WorkTaskEventDto::extract)
                .toList();
    }

    public List<EventSource<KnowledgeDomainDto>> getWorkTaskSeriesAsEventsByKnowledgeDomain(Long scheduleId) {
        List<WorkTask> tasksSeriesByScheduleId = workTaskSeriesRepository.findByWorkProjectSeries_Schedule_Id(scheduleId);
        Map<KnowledgeDomain, List<WorkTask>> knowledgeDomainListMap = tasksSeriesByScheduleId.stream().collect(Collectors.groupingBy(workTaskSeries -> workTaskSeries.getWorkType().getKnowledgeDomain()));
        return knowledgeDomainListMap.entrySet().stream().map(EventSource::extract).toList();
    }
    public List<EventSourceOutlook<KnowledgeDomainDto>> getWorkTaskSeriesAsOutlookEventsByKnowledgeDomain(Long scheduleId) {
        List<WorkTask> tasksSeriesByScheduleId = workTaskSeriesRepository.findByWorkProjectSeries_Schedule_Id(scheduleId);
        Map<KnowledgeDomain, List<WorkTask>> knowledgeDomainListMap = tasksSeriesByScheduleId.stream().collect(Collectors.groupingBy(workTaskSeries -> workTaskSeries.getWorkType().getKnowledgeDomain()));
        return knowledgeDomainListMap.entrySet().stream().map(EventSourceOutlook::extract).toList();
    }
}
