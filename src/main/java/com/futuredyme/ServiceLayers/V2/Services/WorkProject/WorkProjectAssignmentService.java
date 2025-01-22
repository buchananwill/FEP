package com.futuredyme.ServiceLayers.V2.Services.WorkProject;

import com.futuredyme.Dto.CycleSubspansWithIndexAndDayOrdinalDto;
import com.futuredyme.Dto.DataSummaries.GenericTableRecord;
import com.futuredyme.Dto.DataSummaries.GenericTableRow;
import com.futuredyme.Dto.EventSource;
import com.futuredyme.Dto.Generic.Primary.KnowledgeDomainDto;
import com.futuredyme.Dto.Generic.Secondary.OrganizationDto;
import com.futuredyme.Dto.Generic.WorkProjectDto;
import com.futuredyme.Dto.Outlook.EventSourceOutlook;
import com.futuredyme.Dto.WorkTaskEventDto;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Schedule.Schedule;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProject;
import com.futuredyme.Entities.Scheduling.Series.Task.WorkTask;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.Time.Cycle;
import com.futuredyme.EntityViews.WorkTaskCycleSubspanAssignment;
import com.futuredyme.EntityViews.WorkTaskCycleSubspanAssignmentRepository;
import com.futuredyme.EntityViews.time.CycleSubspansWithIndexAndDayOrdinal;
import com.futuredyme.ServiceLayers.Repositories.*;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class WorkProjectAssignmentService {

    private final WorkTaskRepository workTaskRepository;
    private final CycleSubspansWithIndexAndDayOrdinalRepository cycleSubspansWithIndexAndDayOrdinalRepository;
    private final WorkTaskCycleSubspanAssignmentRepository workTaskCycleSubspanAssignmentRepository;
    private final ScheduleRepository scheduleRepository;
    private final OrganizationRepository organizationRepository;
    private final WorkProjectRepository workProjectRepository;

    public WorkProjectAssignmentService(WorkTaskRepository workTaskRepository,
                                        CycleSubspansWithIndexAndDayOrdinalRepository cycleSubspansWithIndexAndDayOrdinalRepository,
                                        WorkTaskCycleSubspanAssignmentRepository workTaskCycleSubspanAssignmentRepository, ScheduleRepository scheduleRepository, OrganizationRepository organizationRepository, WorkProjectRepository workProjectRepository) {
        this.workTaskRepository = workTaskRepository;
        this.cycleSubspansWithIndexAndDayOrdinalRepository = cycleSubspansWithIndexAndDayOrdinalRepository;
        this.workTaskCycleSubspanAssignmentRepository = workTaskCycleSubspanAssignmentRepository;
        this.scheduleRepository = scheduleRepository;
        this.organizationRepository = organizationRepository;
        this.workProjectRepository = workProjectRepository;
    }


    @Transactional(readOnly = true)
    public GenericTableRecord<GenericTableRow<?>, CycleSubspansWithIndexAndDayOrdinalDto, WorkProjectDto, String, Long, Long, Long> getAssignmentTable(Long scheduleId) {
        // OPTION A
        //  1. Fetch WorkProjectAssignments WITHOUT THE COLLECTION DETAILS.
        //  2. Fetch all the WorkTask in a follow-up query, with a graph to include CSGs and CS ids.
        //  3. Use the CS IDs to map against the separately fetched CycleSubspansWithIndexAndDayOrdinalDtos.
        //  4. Convert from leaf DTOs upwards and package inside the containers.

        // OPTION B
        //  1. Create an entirely new view on WorkTask that pulls in the higher tiers of data
        List<WorkTaskCycleSubspanAssignment> workTaskCycleSubspanAssignments = workTaskCycleSubspanAssignmentRepository.findByScheduleId(scheduleId);
        Long cycleId = scheduleRepository.findById(scheduleId).map(Schedule::getCycle).map(Cycle::getId).orElseThrow();
        List<CycleSubspansWithIndexAndDayOrdinal> cycleSubspansWithIndexAndDayOrdinals = cycleSubspansWithIndexAndDayOrdinalRepository.findByCycleId(cycleId);

        //  2. Fetch from this view and extrude into the relevant containers.

        List<CycleSubspansWithIndexAndDayOrdinalDto> cycleSubspansWithIndexAndDayOrdinalDtos = cycleSubspansWithIndexAndDayOrdinals
                .stream()
                .sorted(Comparator.comparing(CycleSubspansWithIndexAndDayOrdinal::getCycleSubspanIndex))
                .map(CycleSubspansWithIndexAndDayOrdinal::convertToDto)
                .toList();


        Map<Long, Map<Long,List<Long>>> organizationIdToLongOneIsCycleSubspanLongTwoIsWorkProject = new HashMap<>();
        Set<Long> workProjectIdSet = new HashSet<>();

        for (WorkTaskCycleSubspanAssignment workTaskCycleSubspanAssignment : workTaskCycleSubspanAssignments) {
            Map<Long, List<Long>> cycleSubspanIdToWorkProjectIdListMap = organizationIdToLongOneIsCycleSubspanLongTwoIsWorkProject.computeIfAbsent(workTaskCycleSubspanAssignment.getOrganizationId(), k -> new HashMap<>());
            List<Long> workProjectIds = cycleSubspanIdToWorkProjectIdListMap.computeIfAbsent(workTaskCycleSubspanAssignment.getId().getCycleSubspanId(), k -> new ArrayList<>());
            Long workProjectId = workTaskCycleSubspanAssignment.getWorkProjectId();
            workProjectIds.add(workProjectId);
            workProjectIdSet.add(workProjectId);
        }

        List<Organization> organizations = organizationRepository.findAllById(workTaskCycleSubspanAssignments.stream().map(WorkTaskCycleSubspanAssignment::getOrganizationId).collect(Collectors.toSet()));

        List<OrganizationDto> organizationDtoList = organizations.stream().map(Organization::convertToDto).sorted(Comparator.comparing(OrganizationDto::getName)).toList();

        Map<String, Map<Long, Long>> rowIdToColumnIdToCellIdMap = new HashMap<>();
        List<GenericTableRow<?>> tableRowList = new ArrayList<>();
        for (OrganizationDto organizationDto : organizationDtoList) {
            Map<Long, List<Long>> listOfWorkProjectsAtThisCycleSubspan = organizationIdToLongOneIsCycleSubspanLongTwoIsWorkProject.get(organizationDto.getId());
            if (listOfWorkProjectsAtThisCycleSubspan != null) {
                boolean hasOverlaps = listOfWorkProjectsAtThisCycleSubspan.values().stream().anyMatch(list -> list.size() > 1);

                // CASE FOR WHEN ORGANIZATION HAS MAXIMUM OF 1 WORK PROJECT SERIES PER CYCLE SUBSPAN
                if (!hasOverlaps) {
                    GenericTableRow<OrganizationDto> organizationDtoGenericTableRow = new GenericTableRow<>(GenericTableRow.createId(organizationDto, Organization.PASCAL_CASE), organizationDto, Organization.PASCAL_CASE);
                    tableRowList.add(organizationDtoGenericTableRow);
                    Map<Long, Long> columnIdToCellIdMap = rowIdToColumnIdToCellIdMap.computeIfAbsent(organizationDtoGenericTableRow.id(), k -> new HashMap<>());
                    listOfWorkProjectsAtThisCycleSubspan.forEach((key, value) -> {
                        if (!value.isEmpty()) {
                            columnIdToCellIdMap.put(key, value.get(0));
                        }
                    });
                }
                // CASE FOR WHEN THE ORGANIZATION HAS OVERLAPPING I.E. SYNCHRONIZED WORK PROJECT PROJECT SERIES
                else {
                    int maxRowsNeeded = listOfWorkProjectsAtThisCycleSubspan.values().stream().mapToInt(List::size).max().orElse(0);
                    List<GenericTableRow<OrganizationDto>> subRowList = new ArrayList<>();
                    for (int i = 0; i < maxRowsNeeded; i++) {
                        subRowList.add(new GenericTableRow<>(GenericTableRow.createIdWithSuffix(organizationDto, Organization.PASCAL_CASE, i), organizationDto, Organization.PASCAL_CASE));
                    }
                    Map<String, List<Long>> subRowCycleSubspanIdList = new HashMap<>();
                    listOfWorkProjectsAtThisCycleSubspan.forEach((cycleSubspanId, assignmentIdList) -> {
                        for (int i = 0, assignmentIdListSize = assignmentIdList.size(); i < assignmentIdListSize; i++) {
                            Long workProjectId = assignmentIdList.get(i);
                            GenericTableRow<OrganizationDto> genericTableRow = subRowList.get(i);
                            subRowCycleSubspanIdList.computeIfAbsent(genericTableRow.id(), k -> new ArrayList<>()).add(cycleSubspanId);
                            Map<Long, Long> longLongMap = rowIdToColumnIdToCellIdMap.computeIfAbsent(genericTableRow.id(), k -> new HashMap<>());
                            longLongMap.put(cycleSubspanId, workProjectId);

                        }
                    });
                    tableRowList.addAll(subRowList);

                }

            }

        }

        List<WorkProjectDto> workProjectDtos = workProjectRepository.findAllById(workProjectIdSet).stream().map(WorkProject::convertToDto).toList();
        Map<Long, WorkProjectDto> idToWorkProjectDtoMap = MappingFunctions.mapIdsToEntities(workProjectDtos);

        return new GenericTableRecord<>(
                tableRowList,
                cycleSubspansWithIndexAndDayOrdinalDtos,
                rowIdToColumnIdToCellIdMap,
                idToWorkProjectDtoMap
        );
    }

    public List<WorkTaskEventDto> getWorkTaskAsEvents(Long scheduleId) {
        List<WorkProject> byWorkProjectScheduleId = workProjectRepository.findBySchedule_Id(scheduleId);
        return byWorkProjectScheduleId.stream()
                .map(WorkProject::getWorkTaskSetView)
                .flatMap(Collection::stream)
                .map(WorkTaskEventDto::extract)
                .toList();
    }

    public List<EventSource<KnowledgeDomainDto>> getWorkTaskAsEventsByKnowledgeDomain(Long scheduleId) {
        List<WorkTask> tasksSeriesByScheduleId = workTaskRepository.findByWorkProject_Schedule_Id(scheduleId);
        Map<KnowledgeDomain, List<WorkTask>> knowledgeDomainListMap = tasksSeriesByScheduleId.stream().collect(Collectors.groupingBy(workTask -> workTask.getWorkType().getKnowledgeDomain()));
        return knowledgeDomainListMap.entrySet().stream().map(EventSource::extract).toList();
    }
    public List<EventSourceOutlook<KnowledgeDomainDto>> getWorkTaskAsOutlookEventsByKnowledgeDomain(Long scheduleId) {
        List<WorkTask> tasksSeriesByScheduleId = workTaskRepository.findByWorkProject_Schedule_Id(scheduleId);
        Map<KnowledgeDomain, List<WorkTask>> knowledgeDomainListMap = tasksSeriesByScheduleId.stream().collect(Collectors.groupingBy(workTask -> workTask.getWorkType().getKnowledgeDomain()));
        return knowledgeDomainListMap.entrySet().stream().map(EventSourceOutlook::extract).toList();
    }
}
