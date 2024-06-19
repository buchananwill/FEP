package com.futuredyme.LibrarySolvingIdeas.LinearInteger;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskBatch;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Dto.DataSummaries.DeliveryAllocationProjection;
import com.futuredyme.Dto.DataSummaries.WorkProjectSeriesProjection;
import com.futuredyme.EducationScheduling.Cycle.CycleWorkerGrouping;
import com.futuredyme.EducationScheduling.Cycle.WorkProjectSeriesCache;
import com.futuredyme.EducationScheduling.Cycle.WorkProjectSeriesFactory;
import com.futuredyme.EducationScheduling.Functions.TimetableQuery;
import com.futuredyme.EducationScheduling.ResourceTestSchedule.PhaseAndPeriodOverlapCheckCalculator;
import com.futuredyme.Entities.Calendar.Schedule;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.ProviderRoleAvailabilityService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkProjectSeriesSchemaService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkProjectionService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.Suitability.AssetRoleSuitabilityService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.Suitability.ProviderRoleSuitabilityService;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;


public class LinearIntegerBuilder {


    private final WorkProjectSeriesSchemaService workProjectSeriesSchemaService;

    private final TimetableQuery timetableQuery;

    private final WorkProjectSeriesCache workProjectSeriesCache;

    private final Schedule schedule;
    private final List<WorkProjectSeriesProjection> workSeriesProjectProjections;
    private final Map<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>, WorkTaskType> batchWorkTaskTypeMap = new HashMap<>();
    private final Map<WorkTaskType, Double> workTaskTypeTotalTasksMap;
    private final Map<WorkTaskType, List<DeliveryAllocationProjection>> workTaskTypeListMap;
    private final LinearIntegerWorkerBuilder linearIntegerWorkerBuilder;
    private List<WorkProjectSeriesFactory> workProjectSeriesFactoryList = new ArrayList<>();
    private List<KnowledgeDomain> knowledgeDomains;
    public LinearIntegerBuilder(
            WorkProjectionService workProjectionService,
            WorkProjectSeriesSchemaService workProjectSeriesSchemaService,
            TimetableQuery timetableQuery,
            WorkProjectSeriesCache workProjectSeriesCache,
            Schedule schedule,
            ProviderRoleSuitabilityService providerRoleSuitabilityService,
            ProviderRoleAvailabilityService providerRoleAvailabilityService,
            AssetRoleSuitabilityService assetRoleSuitabilityService
    ) {
        this.workProjectSeriesSchemaService = workProjectSeriesSchemaService;
        this.timetableQuery = timetableQuery;
        this.workProjectSeriesCache = workProjectSeriesCache;
        this.schedule = schedule;
        this.workSeriesProjectProjections = workProjectionService.getWorkSeriesProjectProjections();
        workTaskTypeListMap = workProjectionService.getWorkTaskTypeListMap(workSeriesProjectProjections);
        workTaskTypeTotalTasksMap = workTaskTypeListMap.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> entry.getValue().stream().map(workProjectionService::flattenDevAlToSum).reduce(Double::sum).orElse(0D)
        ));
        linearIntegerWorkerBuilder = new LinearIntegerWorkerBuilder(
                providerRoleSuitabilityService,
                batchWorkTaskTypeMap,
                workTaskTypeListMap,
                providerRoleAvailabilityService,
                timetableQuery,
                assetRoleSuitabilityService,
                workProjectSeriesFactoryList
        );
    }

    public LinearIntegerWorkerBuilder getLinearIntegerWorkerBuilder() {
        return linearIntegerWorkerBuilder;
    }

    public Deque<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> createFactoryList() {

        Map<UUID, WorkProjectSeriesProjection> schemaIidToProjectionMap = workSeriesProjectProjections.stream().collect(Collectors.toMap(
                wpsp -> wpsp.workProjectSeriesSchema().id(),
                Function.identity()
        ));
        Map<KnowledgeDomain, List<WorkTaskType>> knowledgeDomainWttSortedListMap = workTaskTypeTotalTasksMap.keySet().stream()
                .collect(Collectors.groupingBy(WorkTaskType::getKnowledgeDomain))
                .entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> {
                            List<WorkTaskType> workTaskTypes = new ArrayList<>(entry.getValue());
                            workTaskTypes.sort((type1, type2) -> {
                                Comparator<WorkTaskType> workTaskTypeComparator = Comparator.comparingDouble(workTaskTypeTotalTasksMap::get); // TODO turn this simple total comparator into the comparator of supply:demand
                                int compare = workTaskTypeComparator.compare(type1, type2);
                                return compare != 0 ? compare : type1.hashCode() - type2.hashCode();
                            });
                            return workTaskTypes;
                        }
                ));
        Comparator<KnowledgeDomain> kdDemandComparator = (kd1, kd2) -> {
            if (kd1.equals(kd2)) return 0;
            List<WorkTaskType> workTaskTypes1 = knowledgeDomainWttSortedListMap.get(kd1);
            List<WorkTaskType> workTaskTypes2 = knowledgeDomainWttSortedListMap.get(kd2);
            int shortestListSize = Math.min(workTaskTypes1.size(), workTaskTypes2.size());
            for (int i = 0; i < shortestListSize; i++) {
                WorkTaskType workTaskType1 = workTaskTypes1.get(i);
                WorkTaskType workTaskType2 = workTaskTypes2.get(i);
                Double demand1 = workTaskTypeTotalTasksMap.get(workTaskType1);
                Double demand2 = workTaskTypeTotalTasksMap.get(workTaskType2);
                if (!demand1.equals(demand2)) return demand1.compareTo(demand2);
            }
            Double total1 = workTaskTypes1.stream().map(workTaskTypeTotalTasksMap::get).reduce(Double::sum).orElse(0D);
            Double total2 = workTaskTypes2.stream().map(workTaskTypeTotalTasksMap::get).reduce(Double::sum).orElse(0D);
            if (!total1.equals(total2)) return total1.compareTo(total2);
            if (workTaskTypes1.size() != workTaskTypes2.size()) return workTaskTypes1.size() - workTaskTypes2.size();
            else return kd1.hashCode() - kd2.hashCode();
        };
        knowledgeDomains = new ArrayList<>(knowledgeDomainWttSortedListMap.keySet());
        knowledgeDomains.sort(kdDemandComparator);

        List<WorkProjectSeriesSchema> seriesSchemaList = workProjectSeriesSchemaService.getEntitiesByIdList(schemaIidToProjectionMap.keySet());
        for (WorkProjectSeriesSchema workProjectSeriesSchema : seriesSchemaList) {
            WorkProjectSeriesProjection workProjectSeriesProjection = schemaIidToProjectionMap.get(workProjectSeriesSchema.getId());
            for (int i = 0; i < workProjectSeriesProjection.getMultiplier(); i++) {
                workProjectSeriesFactoryList.add(new WorkProjectSeriesFactory(workProjectSeriesSchema, workProjectSeriesCache, timetableQuery, schedule));
            }
        }

        Comparator<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> batchComparator = // TODO ADD AVAILABILITY COMPONENT TO THIS DATA
                Comparator.comparing(this::getKnowledgeDomainDemandRank) // SORT KNOWLEDGE DOMAIN DEMAND ORDER
                        .thenComparingDouble(this::getWorkTaskTypeTotalDemand) // SORT WORKTASKTYPE DEMAND ORDER
                        .thenComparing((TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping> batch) -> batchWorkTaskTypeMap.get(batch).getId()) // TIE BREAK ON WORKTASKTYPE ID TO KEEP CLUMPING
                        .thenComparing(Comparator.comparing((TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping> batch) -> batch.getTaskSize()).reversed()) // SORT LARGEST TASK FIRST
                        .thenComparing(TaskBatch::getBatchSize); // SORT SMALLEST BATCH FIRST


        Map<WorkTaskType, List<TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>>> taskTypeListMap = workProjectSeriesFactoryList.stream().map(this::getAllTasks)
                .flatMap(Collection::stream)
                .collect(Collectors.groupingBy(tr -> tr.getTaskSource().unboxSource().getWorkTaskType(tr)));
        Map<WorkTaskType, Map<Integer, List<TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>>>> workTaskTypeMapGroupedSize = taskTypeListMap.entrySet()
                .stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().stream().collect(Collectors.groupingBy(TaskRequest::getEntryTokenSize))
                ));
        for (Map.Entry<WorkTaskType, Map<Integer, List<TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>>>> entry : workTaskTypeMapGroupedSize.entrySet()) {
            WorkTaskType workTaskType = entry.getKey();
            if (workTaskType.getName().toLowerCase().contains("carousel")) continue;
            Map<Integer, List<TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>>> value = entry.getValue();
            for (Map.Entry<Integer, List<TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>>> integerListEntry : value.entrySet()) {
                Integer batchTaskSize = integerListEntry.getKey();
                Set<TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>> tasks = new HashSet<>(integerListEntry.getValue());
                while (!tasks.isEmpty()) {
                    Map<TaskSource<WorkProjectSeriesFactory, CycleWorkerGrouping>, List<TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>>> sourceToListMap = tasks.stream().collect(Collectors.groupingBy(TaskRequest::getTaskSource));
                    Set<TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>> firstTaskPerSource = sourceToListMap.values().stream().map(list -> list.get(0)).collect(Collectors.toSet());
                    tasks.removeAll(firstTaskPerSource);
                    batchWorkTaskTypeMap.put(new TaskBatch<>(firstTaskPerSource, 0, batchTaskSize), workTaskType);
                }
            }
        }
        List<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> taskBatches = new ArrayList<>(batchWorkTaskTypeMap.keySet());
        taskBatches.sort(batchComparator);
        this.linearIntegerWorkerBuilder.initRequiredWorkers();
        PhaseAndPeriodOverlapCheckCalculator phaseAndPeriodOverlapCheckCalculator = new PhaseAndPeriodOverlapCheckCalculator(timetableQuery, workProjectSeriesCache);
        workProjectSeriesFactoryList.forEach(factory -> {
            factory.setBoxToConstrainCycle(linearIntegerWorkerBuilder.getBox());
            factory.setAllocationCostFunctionGenerator(phaseAndPeriodOverlapCheckCalculator);
        });

        return new ArrayDeque<>(taskBatches);

    }

    private int getKnowledgeDomainDemandRank(TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping> batch) {
        return knowledgeDomains.indexOf(batchWorkTaskTypeMap.get(batch).getKnowledgeDomain());
    }

    protected Double getWorkTaskTypeTotalDemand(TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping> batch) {
        return workTaskTypeTotalTasksMap.get(batchWorkTaskTypeMap.get(batch));
    }

    private List<TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>> getAllTasks(WorkProjectSeriesFactory workProjectSeriesFactory) {

        List<TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>> taskRequests = new ArrayList<>();
        while (workProjectSeriesFactory.getMaxUnallocatedTokenSize() > 0) {
            taskRequests.add(workProjectSeriesFactory.getLargestUnallocatedTask());
        }
        return taskRequests;
    }




    public Map<Integer, Integer> getTaskObjectives() {
        if (workProjectSeriesFactoryList.isEmpty()) {
            createFactoryList();
        }
        Map<Integer, Integer> responseMap = new HashMap<>();
        for (int i = 0; i < workProjectSeriesFactoryList.size(); i++) {
            responseMap.put(i, workProjectSeriesFactoryList.get(i).getWorkProjectSeriesSchema().getDeliveryAllocationsPerCycle());
        }
        return responseMap;
    }

    public Map<String, Integer> getDailyTaskLimitMap() {
        if (workProjectSeriesFactoryList.isEmpty()) {
            createFactoryList();
        }
        Integer numDays = linearIntegerWorkerBuilder.getNumDays();
        Map<String, Integer> responseMap = new HashMap<>();
        for (int t = 0; t < workProjectSeriesFactoryList.size(); t++) { // t  = task
            int largestTaskSize = workProjectSeriesFactoryList.get(t).getMaxUnallocatedTokenSize();
            for (int d = 0; d < numDays; d++) {
                responseMap.put(t + "_" + d, largestTaskSize);
            }
        }
        return responseMap;
    }

}
