package com.futuredyme.Data.Domain.WorkshopScheduling;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskBatch;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerPool;
import com.futuredyme.Algorithms.QueueTree.WorkerPoolManager;
import com.futuredyme.Data.Generic.Roles.Party.ProviderRoleAvailability;
import com.futuredyme.Data.Generic.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Data.Generic.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Data.Domain.EducationScheduling.Functions.TimetableQuery;
import com.futuredyme.Data.Generic.Time.CycleSubspan;
import com.futuredyme.Data.Generic.Time.CycleSubspanGroup;
import com.futuredyme.Data.Generic.Calendar.Schedule;
import com.futuredyme.Data.Generic.Scheduling.Work.Type.WorkTaskType;
import org.jetbrains.annotations.Nullable;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <h3>Holds:</h3>
 * <ul>
 *     <li>a list of available ProviderPartyRoles</li>
 *     <li>the cycle model</li>
 *     <li>the available CycleSubspanGroups for each ProviderPartyRole</li>
 *     <li>List of schedules generated</li>
 * </ul>
 *
 * <h3>Dispenses:</h3>
 * <ul>
 *     <li>WorkshopTime objects in a WorkerPool, for auctioning into the ServiceProductSeries</li>
 * </ul>
 * */
public class WorkshopWorkerPoolManager implements WorkerPoolManager<WorkshopProjectBuilder, WorkshopTime> {

    private final Map<WorkTaskType, List<ProviderRoleTypeWorkTaskTypeSuitability>> productTypeServiceCompetencyMap;
    private final Map<ProviderRole, List<ProviderRoleAvailability>> providerAvailabilityMap;

    private final Map<ProviderRole, Map<CycleSubspan, ProviderRoleAvailability>> providerAvailabilityMapMap = new HashMap<>();

    private final TimetableQuery timetableQuery;
    
    private final Map<TaskBatch<WorkshopProjectBuilder, WorkshopTime>, WorkerPool<WorkshopProjectBuilder, WorkshopTime>> taskBatchWorkerPoolMap = new HashMap<>();

    private final Map<Schedule, Map<ProviderRole, Set<CycleSubspan>>> scheduleAvailabilityMap = new TreeMap<>(getScheduleComparator());

    private final Map<LocalDateTime, Map<WorkshopTypeSize, Integer>> workshopTypeSizeTimeCache = new HashMap<>();

    private final WorkerDomain<WorkshopProjectBuilder, WorkshopTime> workerDomain;

    public WorkshopWorkerPoolManager(
            Map<WorkTaskType, List<ProviderRoleTypeWorkTaskTypeSuitability>> productTypeServiceCompetencyMap,
            Map<ProviderRole, List<ProviderRoleAvailability>> providerAvailabilityMap,
            TimetableQuery timetableQuery,
            // TODO make sure the startDateTime aligns with the start of the cycle.
            LocalDateTime firstScheduleStartDateTime
    ) {
        this.productTypeServiceCompetencyMap = productTypeServiceCompetencyMap;
        this.providerAvailabilityMap = providerAvailabilityMap;
        Set<Worker<WorkshopProjectBuilder, WorkshopTime>> workshopTimeUnits = providerAvailabilityMap.values().stream().flatMap(List::stream).map(WorkshopTimeUnit::new).collect(Collectors.toSet());
        workerDomain = new WorkerDomain<>(workshopTimeUnits);
        compileProviderAvailabilityMapMap();
        this.timetableQuery = timetableQuery;
        DayOfWeek cycleStartDay = timetableQuery.getCycleStartDay();
        if (!firstScheduleStartDateTime.getDayOfWeek().equals(cycleStartDay)) {
            throw new IllegalArgumentException("Schedule start must align with Cycle start.");
        }
        Schedule firstSchedule = new Schedule(LocalDateTime.now(), firstScheduleStartDateTime);
        compileScheduleAvailability(firstSchedule);
    }

    private void compileProviderAvailabilityMapMap() {
        for (Map.Entry<ProviderRole, List<ProviderRoleAvailability>> providerRoleListEntry : providerAvailabilityMap.entrySet()) {
            ProviderRole key = providerRoleListEntry.getKey();
            Map<CycleSubspan, ProviderRoleAvailability> cycleSubspanProviderAvailabilityMap = providerAvailabilityMapMap.computeIfAbsent(key, k -> new HashMap<>());
            for (ProviderRoleAvailability providerRoleAvailability : providerRoleListEntry.getValue()) {
                cycleSubspanProviderAvailabilityMap.put(providerRoleAvailability.getCycleSubspan(), providerRoleAvailability);
            }
        }
    }

    public void compileSchedulesAvailabilityUntil(LocalDateTime dateToEncompass) {
        ArrayList<Schedule> scheduleArrayList = new ArrayList<>(scheduleAvailabilityMap.keySet());
        while (true) {
            Schedule latestSchedule = scheduleArrayList.get(scheduleArrayList.size() - 1);
            LocalDateTime scheduleFinish = latestSchedule.getFromDate().plusSeconds(timetableQuery.getCycleLengthInSeconds());
            if (scheduleFinish.isBefore(dateToEncompass)) {
                Schedule nextSchedule = new Schedule(LocalDateTime.now(), scheduleFinish);
                scheduleArrayList.add(nextSchedule);
                compileScheduleAvailability(nextSchedule);
            } else {
                return;
            }
        }
    }

    public int calculateTypeSizeTime(LocalDateTime dueDate, WorkshopTypeSize typeSize) {
        Map<WorkshopTypeSize, Integer> workshopTypeSizeIntegerMap = workshopTypeSizeTimeCache.computeIfAbsent(dueDate, k -> new HashMap<>());
        if (workshopTypeSizeIntegerMap.containsKey(typeSize)) return workshopTypeSizeIntegerMap.get(typeSize);
        Set<WorkshopTime> workshopTimes = new HashSet<>();
        List<ProviderRoleTypeWorkTaskTypeSuitability> serviceCompetencies = productTypeServiceCompetencyMap.get(typeSize.workTaskType());
        for (Map.Entry<Schedule, Map<ProviderRole, Set<CycleSubspan>>> scheduleMapEntry : scheduleAvailabilityMap.entrySet()) {
            Schedule key = scheduleMapEntry.getKey();
            if (key.getFromDate().isAfter(dueDate)) break;
            Map<ProviderRole, Set<CycleSubspan>> value = scheduleMapEntry.getValue();

            Set<CycleSubspanGroup> cycleSubspanGroups = new TreeSet<>(timetableQuery.getAllCycleSubspanGroups());
            for (ProviderRoleTypeWorkTaskTypeSuitability providerRoleTypeWorkTaskTypeSuitability : serviceCompetencies) {
                ProviderRole providerRole = providerRoleTypeWorkTaskTypeSuitability.getParty().getProviderRoles().stream().filter(pr -> pr.getProviderRoleType().equals(providerRoleTypeWorkTaskTypeSuitability.getProviderRoleType())).findFirst().orElseThrow();
                Set<CycleSubspan> cycleSubspanSet = value.get(providerRole);
                if (cycleSubspanSet == null ) continue;
                Map<CycleSubspan, ProviderRoleAvailability> cycleSubspanProviderAvailabilityMap = providerAvailabilityMapMap.get(providerRole);
                Set<CycleSubspan> cycleSubspans = new HashSet<>(cycleSubspanSet);
                for (CycleSubspanGroup cycleSubspanGroup : cycleSubspanGroups) {
                    Set<CycleSubspan> cycleSubSpans = cycleSubspanGroup.getCycleSubSpans();
                    if (cycleSubspans.containsAll(cycleSubSpans)) {
                        List<ProviderRoleAvailability> list = cycleSubSpans.stream().map(cycleSubspanProviderAvailabilityMap::get).toList();
                        WorkshopTime workshopTime = new WorkshopTime(key, providerRoleTypeWorkTaskTypeSuitability, cycleSubspanGroup, list);
                        if (workshopTime.getScheduleEvent().getEventEnd().isBefore(dueDate)) {
                            cycleSubspans.removeAll(cycleSubSpans);
                            workshopTimes.add(workshopTime);
                        }
                    }
                }
            }
        }
        int sizeTime = workshopTimes.size();
        workshopTypeSizeIntegerMap.put(typeSize, sizeTime);
        return sizeTime;
    }

    private void compileScheduleAvailability(Schedule schedule) {
        Map<ProviderRole, Set<CycleSubspan>> providerRoleSetMap = scheduleAvailabilityMap.computeIfAbsent(schedule, k -> new HashMap<>());
        for (List<ProviderRoleAvailability> value : providerAvailabilityMap.values()) {
            for (ProviderRoleAvailability providerRoleAvailability : value) {
                Set<CycleSubspan> cycleSubspans = providerRoleSetMap.computeIfAbsent(providerRoleAvailability.getProviderRole(), k -> new HashSet<>());
                cycleSubspans.add(providerRoleAvailability.getCycleSubspan());
            }
        }
    }

    @Override
    public WorkerPool<WorkshopProjectBuilder, WorkshopTime> getWorkerPool(TaskBatch<WorkshopProjectBuilder, WorkshopTime> taskBatch) {
        Set<TaskRequest<WorkshopProjectBuilder, WorkshopTime>> tasks = taskBatch.getTasks();
        List<ProviderRoleTypeWorkTaskTypeSuitability> providerRoleTypeWorkTaskTypeSuitabilityList = tasks.stream().map(TaskRequest::getTaskSource).map(TaskSource::unboxSource).map(WorkshopProjectBuilder::getWorkTaskType).distinct().map(productTypeServiceCompetencyMap::get).flatMap(List::stream).toList();

        int taskSize = taskBatch.getTaskSize();

        List<CycleSubspanGroup> cycleSubspanGroups = timetableQuery.getAllCycleSubspanGroups().stream().filter(cycleSubspanGroup -> cycleSubspanGroup.getSize().equals(taskSize)).sorted().toList();
        
        Set<WorkerGrouping<WorkshopProjectBuilder, WorkshopTime>> bestWorkshopTimes = new HashSet<>();

        for (ProviderRoleTypeWorkTaskTypeSuitability providerRoleTypeWorkTaskTypeSuitability : providerRoleTypeWorkTaskTypeSuitabilityList) {
            WorkshopTime earliestWorkshopTime = getEarliestWorkshopTime(providerRoleTypeWorkTaskTypeSuitability, cycleSubspanGroups);
            if (earliestWorkshopTime != null) bestWorkshopTimes.add(earliestWorkshopTime);
        }

        Set<Worker<WorkshopProjectBuilder, WorkshopTime>> workers = bestWorkshopTimes.stream().map(WorkerGrouping::getWorkers).flatMap(Set::stream).collect(Collectors.toSet());

        WorkerPool<WorkshopProjectBuilder, WorkshopTime> workerPool = new WorkerPool<>(workers);

        workerPool.setDomains(Set.of(workerDomain));

        workerPool.addValidWorkerGroupings(bestWorkshopTimes);

        taskBatchWorkerPoolMap.put(taskBatch, workerPool);

        return workerPool;
    }

    private WorkshopTime getEarliestWorkshopTime(ProviderRoleTypeWorkTaskTypeSuitability providerRoleTypeWorkTaskTypeSuitability, List<CycleSubspanGroup> cycleSubspanGroups) {
        List<ProviderRoleAvailability> providerAvailabilities = providerAvailabilityMap.get(providerRoleTypeWorkTaskTypeSuitability.getParty().getProviderRoles().stream().filter(pr -> pr.getProviderRoleType().equals(providerRoleTypeWorkTaskTypeSuitability.getProviderRoleType())).findFirst().orElseThrow());
        if (providerAvailabilities == null) return null;
        Set<CycleSubspan> cycleSubspans = providerAvailabilities.stream().map(ProviderRoleAvailability::getCycleSubspan).collect(Collectors.toSet());
        boolean potentialWorkshopTimeMatch = cycleSubspanGroups.stream().anyMatch(cycleSubspanGroup -> cycleSubspans.containsAll(cycleSubspanGroup.getCycleSubSpans()));
        if (!potentialWorkshopTimeMatch) return null;
        ProviderRole providerRole = providerRoleTypeWorkTaskTypeSuitability.getParty().getProviderRoles().stream().filter(pr -> pr.getProviderRoleType().equals(providerRoleTypeWorkTaskTypeSuitability.getProviderRoleType())).findFirst().orElseThrow();
        for (Map.Entry<Schedule, Map<ProviderRole, Set<CycleSubspan>>> scheduleMapEntry : scheduleAvailabilityMap.entrySet()) {
            Schedule schedule = scheduleMapEntry.getKey();
            Set<CycleSubspan> cycleSubspansAvailable = scheduleMapEntry.getValue().get(providerRole);
            WorkshopTime schedule1 = lookForWorkshopTime(providerRoleTypeWorkTaskTypeSuitability, cycleSubspanGroups, cycleSubspansAvailable, schedule);
            if (schedule1 != null) return schedule1;
        }
        Schedule schedule = compileNextSchedule();
        Set<CycleSubspan> cycleSubspanAvailability = scheduleAvailabilityMap.get(schedule).get(providerRole);
        return lookForWorkshopTime(providerRoleTypeWorkTaskTypeSuitability, cycleSubspanGroups, cycleSubspanAvailability, schedule);
    }

    private Schedule compileNextSchedule() {
        ArrayList<Schedule> scheduleArrayList = new ArrayList<>(scheduleAvailabilityMap.keySet());
        Schedule schedule = scheduleArrayList.get(scheduleArrayList.size() - 1);
        LocalDateTime fromDate = schedule.getFromDate();
        LocalDateTime localDateTime = fromDate.plusSeconds(timetableQuery.getCycleLengthInSeconds());
        Schedule nextSchedule = new Schedule(LocalDateTime.now(), localDateTime);
        compileScheduleAvailability(nextSchedule);
        return nextSchedule;
    }

    @Nullable
    private WorkshopTime lookForWorkshopTime(ProviderRoleTypeWorkTaskTypeSuitability providerRoleTypeWorkTaskTypeSuitability, List<CycleSubspanGroup> cycleSubspanGroups, Set<CycleSubspan> cycleSubspansAvailable, Schedule schedule) {
        for (CycleSubspanGroup cycleSubspanGroup : cycleSubspanGroups) {
            Set<CycleSubspan> cycleSubspansNeeded = cycleSubspanGroup.getCycleSubSpans();
            if (cycleSubspansAvailable.containsAll(cycleSubspansNeeded)) {
                Map<CycleSubspan, ProviderRoleAvailability> cycleSubspanProviderAvailabilityMap = providerAvailabilityMapMap.get(providerRoleTypeWorkTaskTypeSuitability.getParty().getProviderRoles().stream().filter(pr -> pr.getProviderRoleType().equals(providerRoleTypeWorkTaskTypeSuitability.getProviderRoleType())).findFirst().orElseThrow());
                List<ProviderRoleAvailability> providerRoleAvailabilityList = cycleSubspansNeeded.stream().map(cycleSubspanProviderAvailabilityMap::get).toList();
                return new WorkshopTime(schedule, providerRoleTypeWorkTaskTypeSuitability, cycleSubspanGroup, providerRoleAvailabilityList);
            }
        }
        return null;
    }

    private Comparator<Schedule> getScheduleComparator() {
        return (schedule1, schedule2) -> {
            if (schedule1.equals(schedule2)) return 0;
            else return schedule1.getFromDate().compareTo(schedule2.getFromDate());
        };
    }

    @Override
    public void notifyWorkerPoolSource(TaskBatch<WorkshopProjectBuilder, WorkshopTime> taskBatch) {
        clearTypeSizeTimeCache();
    }

    public void removeWorkshopTimeFromPool(WorkshopTime workshopTime) {
        Schedule schedule = workshopTime.getSchedule();
        ProviderRole providerRole = workshopTime.getServiceCompetency().getParty().getProviderRoles().stream().filter(pr -> pr.getProviderRoleType().equals(workshopTime.getServiceCompetency().getProviderRoleType())).findFirst().orElseThrow();
        Set<CycleSubspan> cycleSubSpans = workshopTime.getCycleSubspanGroup().getCycleSubSpans();
        scheduleAvailabilityMap.get(schedule).get(providerRole).removeAll(cycleSubSpans);
        clearTypeSizeTimeCache();
    }

    private void clearTypeSizeTimeCache() {
        workshopTypeSizeTimeCache.clear();
    }

    public void returnWorkshopTimeToPool(WorkshopTime workshopTime) {
        Schedule schedule = workshopTime.getSchedule();
        ProviderRole providerRole = workshopTime.getServiceCompetency().getParty().getProviderRoles().stream().filter(pr -> pr.getProviderRoleType().equals(workshopTime.getServiceCompetency().getProviderRoleType())).findFirst().orElseThrow();
        Set<CycleSubspan> cycleSubSpans = workshopTime.getCycleSubspanGroup().getCycleSubSpans();
        scheduleAvailabilityMap.get(schedule).get(providerRole).addAll(cycleSubSpans);
        clearTypeSizeTimeCache();
    }
}
