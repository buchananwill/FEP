package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeries;

import com.futuredyme.Dto.DataSummaries.GenericTableRecord;
import com.futuredyme.Dto.DataSummaries.GenericTableRow;
import com.futuredyme.Dto.EventSource;
import com.futuredyme.Dto.Generic.Event;
import com.futuredyme.Dto.Generic.Secondary.KnowledgeDomainDto;
import com.futuredyme.Dto.Generic.Secondary.OrganizationDto;
import com.futuredyme.Dto.Generic.Tertiary.CycleSubspanDto;
import com.futuredyme.Dto.Generic.Tertiary.WorkTaskSeriesDto;
import com.futuredyme.Dto.Generic.WorkProjectSeriesAssignmentDto;
import com.futuredyme.Dto.Generic.WorkProjectSeriesDto;
import com.futuredyme.Dto.Outlook.EventSourceOutlook;
import com.futuredyme.Dto.WorkTaskSeriesEventDto;
import com.futuredyme.Entities.Calendar.Schedule;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeriesAssignment;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeriesRepository;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.ServiceLayers.Repositories.WorkProjectSeriesAssignmentRepository;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTaskSeries;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Scheduling.Build.Managers.ModularScheduleBuilder;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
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
public class WorkProjectSeriesAssignmentService extends AbstractBaseService<WorkProjectSeriesAssignment, WorkProjectSeriesAssignmentDto, Long> {

    private final WorkProjectSeriesAssignmentRepository workProjectSeriesAssignmentRepository;
    private final WorkTaskSeriesRepository workTaskSeriesRepository;

    public WorkProjectSeriesAssignmentService(WorkProjectSeriesAssignmentRepository workProjectSeriesAssignmentRepository,
                                              WorkTaskSeriesRepository workTaskSeriesRepository) {
        this.workProjectSeriesAssignmentRepository = workProjectSeriesAssignmentRepository;
        this.workTaskSeriesRepository = workTaskSeriesRepository;
    }

    @Override
    protected Function<WorkProjectSeriesAssignmentDto, WorkProjectSeriesAssignment> getEntityCreationFunction() {
        return null;
    }

    @Override
    protected PatchFromDto<WorkProjectSeriesAssignment, WorkProjectSeriesAssignmentDto> getPatchingFunction() {
        return null;
    }

    @Override
    protected JpaRepository<WorkProjectSeriesAssignment, Long> getRepository() {
        return workProjectSeriesAssignmentRepository;
    }

    @Override
    protected JpaSpecificationExecutor<WorkProjectSeriesAssignment> getSpecificationExecutor() {
        return workProjectSeriesAssignmentRepository;
    }

    @Override
    protected Specification<WorkProjectSeriesAssignment> createSpecFromDto(WorkProjectSeriesAssignmentDto workProjectSeriesAssignmentDto) {
        Long scheduleId = Optional.ofNullable(workProjectSeriesAssignmentDto).map(
                WorkProjectSeriesAssignmentDto::workProjectSeries
        ).map(WorkProjectSeriesDto::scheduleId).orElse(null);
        return SpecificationUtils.createSpecification(root -> root.get("workProjectSeries").get("schedule").get("id"), scheduleId);
    }

    @Transactional(readOnly = true)
    public GenericTableRecord<GenericTableRow<?>, CycleSubspanDto, WorkProjectSeriesAssignmentDto, String, Long, Long, Long> getAssignmentTable(Long scheduleId) {
        List<WorkProjectSeriesAssignment> assignmentsForThisSchedule = workProjectSeriesAssignmentRepository.findByWorkProjectSeries_Schedule_Id(scheduleId);

        Map<Long, WorkProjectSeriesAssignmentDto> assignmentIdToDtoMap = assignmentsForThisSchedule.stream()
                .collect(Collectors.toMap(
                        WorkProjectSeriesAssignment::getId,
                        WorkProjectSeriesAssignment::convertToDto
                ));
        Schedule schedule = assignmentsForThisSchedule.stream().findFirst().orElseThrow().getWorkProjectSeries().getSchedule();
        List<CycleSubspan> cycleSubSpans = new ArrayList<>(schedule.getCycle().getCycleSubSpans());
        cycleSubSpans.sort(CycleSubspan::compareTo);
        List<CycleSubspanDto> cycleSubspanDtoList = cycleSubSpans
                .stream()
                .map(
                        CycleSubspan::convertToDto
                ).toList();
        Map<Organization, List<WorkProjectSeriesAssignment>> organizationListMap = assignmentsForThisSchedule.stream().collect(Collectors.groupingBy(WorkProjectSeriesAssignment::getOrganization));
        Map<Long, Map<Long,List<Long>>> organizationIdToLongOneIsCycleSubspanLongTwoIsAssignment = new HashMap<>();
        for (Map.Entry<Organization, List<WorkProjectSeriesAssignment>> organizationListEntry : organizationListMap.entrySet()) {
            Map<WorkTaskSeries, WorkProjectSeriesAssignment> taskToAssignmentMap = new HashMap<>();
            Map<Long, List<WorkTaskSeries>> cycleSubspanIdToTaskMap = new HashMap<>();
            for (WorkProjectSeriesAssignment workProjectSeriesAssignment : organizationListEntry.getValue()) {
                workProjectSeriesAssignment.getWorkProjectSeries().getWorkTaskSeriesSetView().forEach(task -> taskToAssignmentMap.put(task, workProjectSeriesAssignment));
            }
            for (WorkTaskSeries workTaskSeries : taskToAssignmentMap.keySet()) {
                workTaskSeries.getCycleSubspans().forEach(tCycleSubspan -> cycleSubspanIdToTaskMap.computeIfAbsent(tCycleSubspan.getId(), k-> new ArrayList<>()).add(workTaskSeries));
            }
            Map<Long, List<Long>> longLongMap = organizationIdToLongOneIsCycleSubspanLongTwoIsAssignment.computeIfAbsent(organizationListEntry.getKey().getId(), k -> new HashMap<>());
            for (CycleSubspan cycleSubSpan : cycleSubSpans) {
                Optional.ofNullable(cycleSubspanIdToTaskMap.get(cycleSubSpan.getId()))
                        .map(List::stream)
                        .ifPresent(stream -> stream.map(taskToAssignmentMap::get)
                            .map(WorkProjectSeriesAssignment::getId)
                            .forEach(assId -> longLongMap.computeIfAbsent(cycleSubSpan.getId(), k -> new ArrayList<>()).add(assId))
                        );
            }
        }

        Comparator<Organization> mostDescendantsComparator = ModularScheduleBuilder.getMostDescendantsComparator();
        Comparator<Organization> organizationNameComparator = ModularScheduleBuilder.getOrganizationNameComparator();
        Comparator<Organization> rootComparator = ModularScheduleBuilder.getRootBasedComparator((org1, org2) -> 0, mostDescendantsComparator.thenComparing(organizationNameComparator).thenComparing(Organization::getId));


        List<Organization> organizations = new ArrayList<>(organizationListMap.keySet());
        organizations.sort(rootComparator);
        List<OrganizationDto> organizationDtoList = organizations.stream().map(Organization::convertToDto).toList();

        Map<String, Map<Long, Long>> rowIdToColumnIdToCellIdMap = new HashMap<>();
        List<GenericTableRow<?>> tableRowList = new ArrayList<>();
        for (OrganizationDto organizationDto : organizationDtoList) {
            Map<Long, List<Long>> longListMap = organizationIdToLongOneIsCycleSubspanLongTwoIsAssignment.get(organizationDto.getId());
            GenericTableRow<OrganizationDto> organizationDtoGenericTableRow = new GenericTableRow<>(GenericTableRow.createId(organizationDto, Organization.PASCAL_CASE), organizationDto, Organization.PASCAL_CASE);
            tableRowList.add(organizationDtoGenericTableRow);
            if (longListMap != null) {
                boolean hasOverlaps = longListMap.values().stream().anyMatch(list -> list.size() > 1);
                if (!hasOverlaps) {
                    Map<Long, Long> columnIdToCellIdMap = rowIdToColumnIdToCellIdMap.computeIfAbsent(organizationDtoGenericTableRow.id(), k -> new HashMap<>());
                    longListMap.forEach((key, value) -> {
                        if (!value.isEmpty()) {
                            columnIdToCellIdMap.put(key, value.get(0));
                        }
                    });
                } else {
                    Map<Long, GenericTableRow<WorkProjectSeriesAssignmentDto>> subRowMap = new HashMap<>();
                    Map<String, List<Long>> subRowCycleSubspanIdList = new HashMap<>();
                    longListMap.forEach((longId, longIdList) -> {
                        for (Long assignmentId : longIdList) {
                            WorkProjectSeriesAssignmentDto workProjectSeriesAssignmentDto = assignmentIdToDtoMap.get(assignmentId);
                            GenericTableRow<WorkProjectSeriesAssignmentDto> genericTableRow = subRowMap.computeIfAbsent(
                                    workProjectSeriesAssignmentDto.getId(),
                                    k -> new GenericTableRow<>(GenericTableRow.createId(workProjectSeriesAssignmentDto, WorkProjectSeriesAssignment.PASCAL_CASE), workProjectSeriesAssignmentDto, WorkProjectSeriesAssignment.PASCAL_CASE)
                            );
                            subRowCycleSubspanIdList.computeIfAbsent(genericTableRow.id(),  k -> new ArrayList<>()).add(longId);
                        }
                    });
                    tableRowList.addAll(subRowMap.values());
                    subRowMap.values().forEach(gtr -> {
                        List<Long> longList = subRowCycleSubspanIdList.get(gtr.id());
                        WorkProjectSeriesAssignmentDto data = gtr.data();
                        Long assignmentID = data.getId();
                        Map<Long, Long> longLongMap = rowIdToColumnIdToCellIdMap.computeIfAbsent(gtr.id(), k -> new HashMap<>());
                        longList.forEach(longCsId -> longLongMap.put(longCsId, assignmentID));
                    });
                }

            }

        }


        return new GenericTableRecord<>(
                tableRowList,
                cycleSubspanDtoList,
                rowIdToColumnIdToCellIdMap,
                assignmentIdToDtoMap
        );
    }

    public List<WorkTaskSeriesEventDto> getWorkTaskSeriesAsEvents(Long scheduleId) {
        List<WorkProjectSeriesAssignment> byWorkProjectSeriesScheduleId = workProjectSeriesAssignmentRepository.findByWorkProjectSeries_Schedule_Id(scheduleId);
        return byWorkProjectSeriesScheduleId.stream()
                .map(WorkProjectSeriesAssignment::getWorkProjectSeries)
                .map(WorkProjectSeries::getWorkTaskSeriesSetView)
                .flatMap(Collection::stream)
                .map(WorkTaskSeriesEventDto::extract)
                .toList();
    }

    public List<EventSource<KnowledgeDomainDto>> getWorkTaskSeriesAsEventsByKnowledgeDomain(Long scheduleId) {
        List<WorkTaskSeries> tasksSeriesByScheduleId = workTaskSeriesRepository.findByWorkProjectSeries_Schedule_Id(scheduleId);
        Map<KnowledgeDomain, List<WorkTaskSeries>> knowledgeDomainListMap = tasksSeriesByScheduleId.stream().collect(Collectors.groupingBy(workTaskSeries -> workTaskSeries.getWorkTaskType().getKnowledgeDomain()));
        return knowledgeDomainListMap.entrySet().stream().map(EventSource::extract).toList();
    }
    public List<EventSourceOutlook<KnowledgeDomainDto>> getWorkTaskSeriesAsOutlookEventsByKnowledgeDomain(Long scheduleId) {
        List<WorkTaskSeries> tasksSeriesByScheduleId = workTaskSeriesRepository.findByWorkProjectSeries_Schedule_Id(scheduleId);
        Map<KnowledgeDomain, List<WorkTaskSeries>> knowledgeDomainListMap = tasksSeriesByScheduleId.stream().collect(Collectors.groupingBy(workTaskSeries -> workTaskSeries.getWorkTaskType().getKnowledgeDomain()));
        return knowledgeDomainListMap.entrySet().stream().map(EventSourceOutlook::extract).toList();
    }
}
