package com.futuredyme.DomainData.WorkshopScheduling.Logical;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskBatch;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerPool;
import com.futuredyme.Algorithms.QueueTree.WorkerPoolManager;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ProviderAvailability;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ProviderRole;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ServiceCompetency;
import com.futuredyme.GenericData.Timetables.Functions.TimetableQuery;
import com.futuredyme.GenericData.Timetables.Models.CycleSubspan;
import com.futuredyme.GenericData.Timetables.Models.CycleSubspanGroup;
import com.futuredyme.GenericData.Calendar.Schedule;
import com.futuredyme.GenericData.Services.ServiceProductType;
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
public class WorkshopWorkerPoolManager implements WorkerPoolManager<WorkshopSeriesBuilder, WorkshopTime> {

    private final Map<ServiceProductType, List<ServiceCompetency>> productTypeServiceCompetencyMap;
    private final Map<ProviderRole, List<ProviderAvailability>> providerAvailabilityMap;

    private final Map<ProviderRole, Map<CycleSubspan, ProviderAvailability>> providerAvailabilityMapMap = new HashMap<>();

    private final TimetableQuery timetableQuery;
    
    private final Map<TaskBatch<WorkshopSeriesBuilder, WorkshopTime>, WorkerPool<WorkshopSeriesBuilder, WorkshopTime>> taskBatchWorkerPoolMap = new HashMap<>();

    private final Map<Schedule, Map<ProviderRole, Set<CycleSubspan>>> scheduleAvailabilityMap = new TreeMap<>(getScheduleComparator());

    private final Map<LocalDateTime, Map<WorkshopTypeSize, Integer>> workshopTypeSizeTimeCache = new HashMap<>();

    private final WorkerDomain<WorkshopSeriesBuilder, WorkshopTime> workerDomain;

    public WorkshopWorkerPoolManager(
            Map<ServiceProductType, List<ServiceCompetency>> productTypeServiceCompetencyMap,
            Map<ProviderRole, List<ProviderAvailability>> providerAvailabilityMap,
            TimetableQuery timetableQuery,
            // TODO make sure the startDateTime aligns with the start of the cycle.
            LocalDateTime firstScheduleStartDateTime
    ) {
        this.productTypeServiceCompetencyMap = productTypeServiceCompetencyMap;
        this.providerAvailabilityMap = providerAvailabilityMap;
        Set<Worker<WorkshopSeriesBuilder, WorkshopTime>> workshopTimeUnits = providerAvailabilityMap.values().stream().flatMap(List::stream).map(WorkshopTimeUnit::new).collect(Collectors.toSet());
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
        for (Map.Entry<ProviderRole, List<ProviderAvailability>> providerRoleListEntry : providerAvailabilityMap.entrySet()) {
            ProviderRole key = providerRoleListEntry.getKey();
            Map<CycleSubspan, ProviderAvailability> cycleSubspanProviderAvailabilityMap = providerAvailabilityMapMap.computeIfAbsent(key, k -> new HashMap<>());
            for (ProviderAvailability providerAvailability : providerRoleListEntry.getValue()) {
                cycleSubspanProviderAvailabilityMap.put(providerAvailability.getCycleSubspan(), providerAvailability);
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
        List<ServiceCompetency> serviceCompetencies = productTypeServiceCompetencyMap.get(typeSize.serviceProductType());
        for (Map.Entry<Schedule, Map<ProviderRole, Set<CycleSubspan>>> scheduleMapEntry : scheduleAvailabilityMap.entrySet()) {
            Schedule key = scheduleMapEntry.getKey();
            if (key.getFromDate().isAfter(dueDate)) break;
            Map<ProviderRole, Set<CycleSubspan>> value = scheduleMapEntry.getValue();

            Set<CycleSubspanGroup> cycleSubspanGroups = new TreeSet<>(timetableQuery.getAllCycleSubspanGroups());
            for (ServiceCompetency serviceCompetency : serviceCompetencies) {
                ProviderRole providerRole = serviceCompetency.getProviderRole();
                Set<CycleSubspan> cycleSubspanSet = value.get(providerRole);
                if (cycleSubspanSet == null ) continue;
                Map<CycleSubspan, ProviderAvailability> cycleSubspanProviderAvailabilityMap = providerAvailabilityMapMap.get(providerRole);
                Set<CycleSubspan> cycleSubspans = new HashSet<>(cycleSubspanSet);
                for (CycleSubspanGroup cycleSubspanGroup : cycleSubspanGroups) {
                    Set<CycleSubspan> cycleSubSpans = cycleSubspanGroup.getCycleSubSpans();
                    if (cycleSubspans.containsAll(cycleSubSpans)) {
                        List<ProviderAvailability> list = cycleSubSpans.stream().map(cycleSubspanProviderAvailabilityMap::get).toList();
                        WorkshopTime workshopTime = new WorkshopTime(key, serviceCompetency, cycleSubspanGroup, list);
                        if (workshopTime.getScheduleWorkshopTime().getEventEnd().isBefore(dueDate)) {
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
        for (List<ProviderAvailability> value : providerAvailabilityMap.values()) {
            for (ProviderAvailability providerAvailability : value) {
                Set<CycleSubspan> cycleSubspans = providerRoleSetMap.computeIfAbsent(providerAvailability.getProviderPartyRole(), k -> new HashSet<>());
                cycleSubspans.add(providerAvailability.getCycleSubspan());
            }
        }
    }

    @Override
    public WorkerPool<WorkshopSeriesBuilder, WorkshopTime> getWorkerPool(TaskBatch<WorkshopSeriesBuilder, WorkshopTime> taskBatch) {
        Set<TaskRequest<WorkshopSeriesBuilder, WorkshopTime>> tasks = taskBatch.getTasks();
        List<ServiceCompetency> serviceCompetencyList = tasks.stream().map(TaskRequest::getTaskSource).map(TaskSource::unboxSource).map(WorkshopSeriesBuilder::getServiceProductType).distinct().map(productTypeServiceCompetencyMap::get).flatMap(List::stream).toList();

        int taskSize = taskBatch.getTaskSize();

        List<CycleSubspanGroup> cycleSubspanGroups = timetableQuery.getAllCycleSubspanGroups().stream().filter(cycleSubspanGroup -> cycleSubspanGroup.getSize().equals(taskSize)).sorted().toList();
        
        Set<WorkerGrouping<WorkshopSeriesBuilder, WorkshopTime>> bestWorkshopTimes = new HashSet<>();

        for (ServiceCompetency serviceCompetency : serviceCompetencyList) {
            WorkshopTime earliestWorkshopTime = getEarliestWorkshopTime(serviceCompetency, cycleSubspanGroups);
            if (earliestWorkshopTime != null) bestWorkshopTimes.add(earliestWorkshopTime);
        }

        Set<Worker<WorkshopSeriesBuilder, WorkshopTime>> workers = bestWorkshopTimes.stream().map(WorkerGrouping::getWorkers).flatMap(Set::stream).collect(Collectors.toSet());

        WorkerPool<WorkshopSeriesBuilder, WorkshopTime> workerPool = new WorkerPool<>(workers);

        workerPool.setDomains(Set.of(workerDomain));

        workerPool.addValidWorkerGroupings(bestWorkshopTimes);

        taskBatchWorkerPoolMap.put(taskBatch, workerPool);

        return workerPool;
    }

    private WorkshopTime getEarliestWorkshopTime(ServiceCompetency serviceCompetency, List<CycleSubspanGroup> cycleSubspanGroups) {
        List<ProviderAvailability> providerAvailabilities = providerAvailabilityMap.get(serviceCompetency.getProviderRole());
        if (providerAvailabilities == null) return null;
        Set<CycleSubspan> cycleSubspans = providerAvailabilities.stream().map(ProviderAvailability::getCycleSubspan).collect(Collectors.toSet());
        boolean potentialWorkshopTimeMatch = cycleSubspanGroups.stream().anyMatch(cycleSubspanGroup -> cycleSubspans.containsAll(cycleSubspanGroup.getCycleSubSpans()));
        if (!potentialWorkshopTimeMatch) return null;
        ProviderRole providerRole = serviceCompetency.getProviderRole();
        for (Map.Entry<Schedule, Map<ProviderRole, Set<CycleSubspan>>> scheduleMapEntry : scheduleAvailabilityMap.entrySet()) {
            Schedule schedule = scheduleMapEntry.getKey();
            Set<CycleSubspan> cycleSubspansAvailable = scheduleMapEntry.getValue().get(providerRole);
            WorkshopTime schedule1 = lookForWorkshopTime(serviceCompetency, cycleSubspanGroups, cycleSubspansAvailable, schedule);
            if (schedule1 != null) return schedule1;
        }
        Schedule schedule = compileNextSchedule();
        Set<CycleSubspan> cycleSubspanAvailability = scheduleAvailabilityMap.get(schedule).get(providerRole);
        return lookForWorkshopTime(serviceCompetency, cycleSubspanGroups, cycleSubspanAvailability, schedule);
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
    private WorkshopTime lookForWorkshopTime(ServiceCompetency serviceCompetency, List<CycleSubspanGroup> cycleSubspanGroups, Set<CycleSubspan> cycleSubspansAvailable, Schedule schedule) {
        for (CycleSubspanGroup cycleSubspanGroup : cycleSubspanGroups) {
            Set<CycleSubspan> cycleSubspansNeeded = cycleSubspanGroup.getCycleSubSpans();
            if (cycleSubspansAvailable.containsAll(cycleSubspansNeeded)) {
                Map<CycleSubspan, ProviderAvailability> cycleSubspanProviderAvailabilityMap = providerAvailabilityMapMap.get(serviceCompetency.getProviderRole());
                List<ProviderAvailability> providerAvailabilityList = cycleSubspansNeeded.stream().map(cycleSubspanProviderAvailabilityMap::get).toList();
                return new WorkshopTime(schedule, serviceCompetency, cycleSubspanGroup, providerAvailabilityList);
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
    public void notifyWorkerPoolSource(TaskBatch<WorkshopSeriesBuilder, WorkshopTime> taskBatch) {
        clearTypeSizeTimeCache();
    }

    public void removeWorkshopTimeFromPool(WorkshopTime workshopTime) {
        Schedule schedule = workshopTime.getSchedule();
        ProviderRole providerRole = workshopTime.getServiceCompetency().getProviderRole();
        Set<CycleSubspan> cycleSubSpans = workshopTime.getCycleSubspanGroup().getCycleSubSpans();
        scheduleAvailabilityMap.get(schedule).get(providerRole).removeAll(cycleSubSpans);
        clearTypeSizeTimeCache();
    }

    private void clearTypeSizeTimeCache() {
        workshopTypeSizeTimeCache.clear();
    }

    public void returnWorkshopTimeToPool(WorkshopTime workshopTime) {
        Schedule schedule = workshopTime.getSchedule();
        ProviderRole providerRole = workshopTime.getServiceCompetency().getProviderRole();
        Set<CycleSubspan> cycleSubSpans = workshopTime.getCycleSubspanGroup().getCycleSubSpans();
        scheduleAvailabilityMap.get(schedule).get(providerRole).addAll(cycleSubSpans);
        clearTypeSizeTimeCache();
    }
}
