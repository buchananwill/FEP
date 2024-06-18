package com.futuredyme.LibrarySolvingIdeas.LinearInteger;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskBatch;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerPool;
import com.futuredyme.Algorithms.QueueTree.WorkerPoolManager;
import com.futuredyme.Dto.DataSummaries.DeliveryAllocationProjection;
import com.futuredyme.Dto.Generic.Tertiary.ProviderRoleAvailabilityDto;
import com.futuredyme.Dto.Generic.Tertiary.ProviderRoleTypeWorkTaskTypeSuitabilityDto;
import com.futuredyme.EducationScheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.EducationScheduling.Cycle.CycleWorker;
import com.futuredyme.EducationScheduling.Cycle.CycleWorkerGrouping;
import com.futuredyme.EducationScheduling.Cycle.WorkProjectSeriesFactory;
import com.futuredyme.EducationScheduling.Functions.TimetableQuery;
import com.futuredyme.EducationScheduling.ResourceTestSchedule.PartySpecificCycleWorker;
import com.futuredyme.EducationScheduling.ResourceTestSchedule.PartySpecificCycleWorkerGrouping;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Roles.AvailabilityCode;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleAvailability;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.ProviderRoleAvailabilityService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.Suitability.ProviderRoleSuitabilityService;

import java.util.*;
import java.util.stream.Collectors;

public class LinearIntegerWorkerBuilder implements WorkerPoolManager<WorkProjectSeriesFactory, CycleWorkerGrouping> {

    private final ProviderRoleSuitabilityService providerRoleSuitabilityService;
    private final Map<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>, WorkTaskType> batchWorkTaskTypeMap;
    private final Map<WorkTaskType, List<DeliveryAllocationProjection>> workTaskTypeListMap;
    private final ProviderRoleAvailabilityService providerRoleAvailabilityService;
    private final TimetableQuery timetableQuery;
    private Map<Party, List<WorkTaskType>> partyToWorkTaskTypeListMap;
    private NoOverlapDomainBox noOverlapDomainBox;
    private Map<WorkTaskType, Set<Party>> workTaskTypePartySetMap;
    private Map<Party, List<PartySpecificCycleWorker>> partyToCycleWorkerMap;
    private Map<Party, List<ProviderRoleAvailability>> partyToAvailabilityListMap;
    private List<Party> partyList;


    public LinearIntegerWorkerBuilder(ProviderRoleSuitabilityService providerRoleSuitabilityService, Map<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>, WorkTaskType> batchWorkTaskTypeMap, Map<WorkTaskType, List<DeliveryAllocationProjection>> workTaskTypeListMap, ProviderRoleAvailabilityService providerRoleAvailabilityService, TimetableQuery timetableQuery) {
        this.providerRoleSuitabilityService = providerRoleSuitabilityService;
        this.batchWorkTaskTypeMap = batchWorkTaskTypeMap;
        this.workTaskTypeListMap = workTaskTypeListMap;
        this.providerRoleAvailabilityService = providerRoleAvailabilityService;
        this.timetableQuery = timetableQuery;
    }

    public void initRequiredWorkers() {
        List<ProviderRoleTypeWorkTaskTypeSuitabilityDto> exampleSuitablilityList = workTaskTypeListMap.keySet().stream().map(wtt -> new ProviderRoleTypeWorkTaskTypeSuitabilityDto.Builder()
                .workTaskTypeId(wtt.getId()).build()
        ).toList();
        List<ProviderRoleTypeWorkTaskTypeSuitability> suitabilityList = providerRoleSuitabilityService.getEntitiesFromDtoExampleList(exampleSuitablilityList);
        Map<WorkTaskType, List<ProviderRoleTypeWorkTaskTypeSuitability>> workTaskTypeSuitabilityListMap = suitabilityList.stream().collect(Collectors.groupingBy(ProviderRoleTypeWorkTaskTypeSuitability::getWorkTaskType));
        workTaskTypePartySetMap = workTaskTypeSuitabilityListMap.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> entry.getValue().stream().map(ProviderRoleTypeWorkTaskTypeSuitability::getParty).collect(Collectors.toSet())
        ));
        Map<Party, List<ProviderRoleTypeWorkTaskTypeSuitability>> partySuitabilityListMap = suitabilityList.stream().collect(Collectors.groupingBy(ProviderRoleTypeWorkTaskTypeSuitability::getParty));
        List<ProviderRoleAvailabilityDto> availabilityExampleList = partySuitabilityListMap.keySet().stream().map(party -> new ProviderRoleAvailabilityDto(null, null, party.getId(), null, AvailabilityCode.TRUE.ordinal())).toList();
        List<ProviderRoleAvailability> availabilities = providerRoleAvailabilityService.getEntitiesFromDtoExampleList(availabilityExampleList);

        partyToAvailabilityListMap = availabilities.stream().collect(Collectors.groupingBy(ProviderRoleAvailability::getParty));
        partyList = partyToAvailabilityListMap.keySet().stream().toList();
        Map<CycleSubspan, List<ProviderRoleAvailability>> cycleSubspanAvailbilityListMap = availabilities.stream().collect(Collectors.groupingBy(ProviderRoleAvailability::getCycleSubspan));
        Map<CycleSubspan, Set<Party>> cycleSubspanAvailabilitySetMap = cycleSubspanAvailbilityListMap.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> entry.getValue().stream().map(ProviderRoleAvailability::getParty).collect(Collectors.toSet())
        ));
        partyToWorkTaskTypeListMap = partySuitabilityListMap.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> entry.getValue().stream().map(ProviderRoleTypeWorkTaskTypeSuitability::getWorkTaskType).distinct().toList()
        ));




    }


    @Override
    public WorkerPool<WorkProjectSeriesFactory, CycleWorkerGrouping> getWorkerPool(TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping> taskBatch) {
        WorkTaskType workTaskType = batchWorkTaskTypeMap.get(taskBatch);
        Set<Party> parties = workTaskTypePartySetMap.get(workTaskType);
        if (parties == null) {
            System.out.println(workTaskType);
            return new WorkerPool<>(new HashSet<>());
        };
        Set<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> partySpecificCycleWorkers = parties.stream()
                        .map(partyToCycleWorkerMap::get)
                        .flatMap(List::stream)
                        .collect(Collectors.toSet());
        Set<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> unAssignedWorkersFullHierarchy = noOverlapDomainBox.getUnAssignedWorkersFullHierarchy();
        Set<Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> filteredWorkersByWorkType = unAssignedWorkersFullHierarchy
                .stream()
                .filter(partySpecificCycleWorkers::contains)
                .collect(Collectors.toSet());
        WorkerPool<WorkProjectSeriesFactory, CycleWorkerGrouping> workerPool = new WorkerPool<>(filteredWorkersByWorkType);
        workerPool.setDomains(noOverlapDomainBox.getDomains());
        return workerPool;

    }

    @Override
    public void notifyWorkerPoolSource(TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping> taskBatch) {
        noOverlapDomainBox.notifyFullStack();
    }

    protected Integer getPartyVersatilityValue(Party party) {
        return partyToWorkTaskTypeListMap.get(party).size();
    }

    public NoOverlapDomainBox getBox() {
        return noOverlapDomainBox;
    }

    public Map<String, Integer> getWorkerDailyCapacityMap() {
        Map<String, Integer> responseMap = new HashMap<>();
        Set<CycleSubspan> cycleSubspans = timetableQuery.getCycleSubspans();
        Map<Integer, List<CycleSubspan>> collect = cycleSubspans.stream().collect(Collectors.groupingBy(CycleSubspan::getZeroIndexedCycleDay));
        List<Integer> dayIndexList = new ArrayList<>(collect.keySet());
        dayIndexList.sort(Comparator.comparingInt(Integer::intValue));
        for (int i = 0; i < partyList.size(); i++) {
            Party party = partyList.get(i);
            List<ProviderRoleAvailability> providerRoleAvailabilities = partyToAvailabilityListMap.get(party);
            Map<Integer, List<ProviderRoleAvailability>> cycleDayToAvailabilityCountMap = providerRoleAvailabilities.stream().collect(Collectors.groupingBy(avail -> avail.getCycleSubspan().getZeroIndexedCycleDay()));
            for (int j = 0; j < dayIndexList.size(); j++) {
                String workerDayKey = i + "_" + j;
                Integer availabilityConstraint = Optional.ofNullable(cycleDayToAvailabilityCountMap.get(dayIndexList.get(i))).map(List::size).orElse(0);
                responseMap.put(workerDayKey, availabilityConstraint);
            }
        }
        return responseMap;
    }

}
