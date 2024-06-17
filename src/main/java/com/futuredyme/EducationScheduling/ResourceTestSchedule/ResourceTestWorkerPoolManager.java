package com.futuredyme.EducationScheduling.ResourceTestSchedule;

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
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Roles.AvailabilityCode;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleAvailability;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.ProviderRoleAvailabilityService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.Suitability.ProviderRoleSuitabilityService;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class ResourceTestWorkerPoolManager implements WorkerPoolManager<WorkProjectSeriesFactory, CycleWorkerGrouping> {

    private final ProviderRoleSuitabilityService providerRoleSuitabilityService;
    private final Map<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>, WorkTaskType> batchWorkTaskTypeMap;
    private final Map<WorkTaskType, List<DeliveryAllocationProjection>> workTaskTypeListMap;
    private final ProviderRoleAvailabilityService providerRoleAvailabilityService;
    private final TimetableQuery timetableQuery;
    private Map<Party, List<WorkTaskType>> partyToWorkTaskTypeListMap;
    private NoOverlapDomainBox noOverlapDomainBox;
    private Map<WorkTaskType, Set<Party>> workTaskTypePartySetMap;
    private Map<Party, List<PartySpecificCycleWorker>> partyToCycleWorkerMap;


    public ResourceTestWorkerPoolManager(ProviderRoleSuitabilityService providerRoleSuitabilityService, Map<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>, WorkTaskType> batchWorkTaskTypeMap, Map<WorkTaskType, List<DeliveryAllocationProjection>> workTaskTypeListMap, ProviderRoleAvailabilityService providerRoleAvailabilityService, TimetableQuery timetableQuery) {
        this.providerRoleSuitabilityService = providerRoleSuitabilityService;
        this.batchWorkTaskTypeMap = batchWorkTaskTypeMap;
        this.workTaskTypeListMap = workTaskTypeListMap;
        this.providerRoleAvailabilityService = providerRoleAvailabilityService;
        this.timetableQuery = timetableQuery;
    }

    protected void initRequiredWorkers() {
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
        Map<Party, List<ProviderRoleAvailability>> partyToAvailabilityListMap = availabilities.stream().collect(Collectors.groupingBy(ProviderRoleAvailability::getParty));
        Map<CycleSubspan, List<ProviderRoleAvailability>> cycleSubspanAvailbilityListMap = availabilities.stream().collect(Collectors.groupingBy(ProviderRoleAvailability::getCycleSubspan));
        Map<CycleSubspan, Set<Party>> cycleSubspanAvailabilitySetMap = cycleSubspanAvailbilityListMap.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> entry.getValue().stream().map(ProviderRoleAvailability::getParty).collect(Collectors.toSet())
        ));
        partyToWorkTaskTypeListMap = partySuitabilityListMap.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> entry.getValue().stream().map(ProviderRoleTypeWorkTaskTypeSuitability::getWorkTaskType).distinct().toList()
        ));


        List<List<PartySpecificCycleWorker>> listList = cycleSubspanAvailbilityListMap.keySet()
                .stream().collect(Collectors.groupingBy(CycleSubspan::getZeroIndexedCycleDay)) // Make domains by grouping on day
                .values().stream() // only need the lists, not the day indices
                .map(list -> list.stream().map(CycleWorker::new).collect(Collectors.toSet())) // wrap the CycleSubspan in a worker
                .map(list -> list.stream().map(cycleWorker -> {
                    List<ProviderRoleAvailability> providerRoleAvailabilities = cycleSubspanAvailbilityListMap.get(cycleWorker.getCycleSubSpan());
                    return providerRoleAvailabilities.stream().map(availability -> new PartySpecificCycleWorker(cycleWorker, availability.getParty(), this)).toList();
                }).flatMap(List::stream).toList())
                .toList();// Expand every CycleWorkers into a list of PartySpecificWorkers, and then flatten
        List<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> workerDomains = listList.stream()
                .map(list -> new WorkerDomain<>(new HashSet<>(list)))
                .toList();
        partyToCycleWorkerMap = listList.stream().flatMap(List::stream)
                .collect(Collectors.groupingBy(PartySpecificCycleWorker::getParty));

        List<PartySpecificCycleWorkerGrouping> partySpecificCycleWorkerGroupings = timetableQuery.getAllCycleSubspanGroups().stream()
                .map(CycleWorkerGrouping::new)
                .map(cwg -> {
                    Set<CycleSubspan> cycleSubSpans = cwg.getCycleSubspanGroup().getCycleSubSpans();
                    return partyToAvailabilityListMap.keySet().stream()
                            .filter(party -> cycleSubSpans.stream().allMatch(subspan -> cycleSubspanAvailabilitySetMap.get(subspan).contains(party)))
                            .map(party -> new PartySpecificCycleWorkerGrouping(cwg, party, this))
                            .toList();
                })
                .flatMap(List::stream)
                .toList();

        for (WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping> domain : workerDomains) {
            for (PartySpecificCycleWorkerGrouping partySpecificCycleWorkerGrouping : partySpecificCycleWorkerGroupings) {
                domain.addSubDomain(partySpecificCycleWorkerGrouping);
            }
        }
        noOverlapDomainBox = new NoOverlapDomainBox(new HashSet<>(workerDomains));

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
}
