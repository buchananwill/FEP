package com.futuredyme.EducationScheduling.ResourceTestSchedule;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskBatch;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskRequest;
import com.futuredyme.Algorithms.QueueTree.TaskQueueBuilder;
import com.futuredyme.Algorithms.QueueTree.WorkerPoolManager;
import com.futuredyme.Dto.DataSummaries.DeliveryAllocationProjection;
import com.futuredyme.Dto.DataSummaries.WorkProjectSeriesProjection;
import com.futuredyme.EducationScheduling.Cycle.WorkProjectSeriesCache;
import com.futuredyme.EducationScheduling.Cycle.WorkProjectSeriesFactory;
import com.futuredyme.EducationScheduling.Cycle.CycleWorkerGrouping;
import com.futuredyme.EducationScheduling.Functions.TimetableQuery;
import com.futuredyme.Entities.Calendar.Schedule;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkProjectSeriesSchemaService;
import com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeriesSchema.WorkProjectionService;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.futuredyme.EducationScheduling.BuildManager.OrganizationHierarchyTaskQueueBuilder.ZERO_TOKEN_SIZE;


public class ResourceTestQueueBuilder implements TaskQueueBuilder<WorkProjectSeriesFactory, CycleWorkerGrouping> {

    private final WorkProjectionService workProjectionService;

    private final WorkProjectSeriesSchemaService workProjectSeriesSchemaService;

    private final TimetableQuery timetableQuery;

    private final WorkProjectSeriesCache workProjectSeriesCache;

    private final Schedule schedule;

    public ResourceTestQueueBuilder(
            WorkProjectionService workProjectionService,
            WorkProjectSeriesSchemaService workProjectSeriesSchemaService, TimetableQuery timetableQuery, WorkProjectSeriesCache workProjectSeriesCache, Schedule schedule) {
        this.workProjectionService = workProjectionService;
        this.workProjectSeriesSchemaService = workProjectSeriesSchemaService;
        this.timetableQuery = timetableQuery;
        this.workProjectSeriesCache = workProjectSeriesCache;
        this.schedule = schedule;
    }

    @Override
    public Deque<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> getTaskBatchForwardsDeque() {

        List<WorkProjectSeriesProjection> workSeriesProjectProjections = workProjectionService.getWorkSeriesProjectProjections();
        Map<WorkTaskType, List<DeliveryAllocationProjection>> workTaskTypeListMap = workProjectionService.getWorkTaskTypeListMap(workSeriesProjectProjections);
        Map<WorkTaskType, Double> workTaskTypeTotalTasksMap = workTaskTypeListMap.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> entry.getValue().stream().map(workProjectionService::flattenDevAlToSum).reduce(Double::sum).orElse(0D)
        ));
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
        List<KnowledgeDomain> knowledgeDomains = new ArrayList<>(knowledgeDomainWttSortedListMap.keySet());
        knowledgeDomains.sort(kdDemandComparator);

        List<WorkProjectSeriesSchema> seriesSchemaList = workProjectSeriesSchemaService.getEntitiesByIdList(schemaIidToProjectionMap.keySet());
        List<WorkProjectSeriesFactory> workProjectSeriesFactoryList = new ArrayList<>();
        for (WorkProjectSeriesSchema workProjectSeriesSchema : seriesSchemaList) {
            WorkProjectSeriesProjection workProjectSeriesProjection = schemaIidToProjectionMap.get(workProjectSeriesSchema.getId());
            for (int i = 0; i < workProjectSeriesProjection.getMultiplier(); i++) {
                workProjectSeriesFactoryList.add(new WorkProjectSeriesFactory(workProjectSeriesSchema, workProjectSeriesCache, timetableQuery, schedule));
            }
        }

        Map<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>, WorkTaskType> batchWorkTaskTypeMap = new HashMap<>();

        Comparator<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>> batchComparator = Comparator.comparing(batch -> {
            return knowledgeDomains.indexOf(batchWorkTaskTypeMap.get(batch).getKnowledgeDomain());
        }); // TODO FINISH THIS COMPARATOR


        Map<WorkTaskType, List<TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>>> taskTypeListMap = workProjectSeriesFactoryList.stream().map(this::getAllTasks)
                .flatMap(Collection::stream)
                .collect(Collectors.groupingBy(tr -> tr.getTaskSource().unboxSource().getWorkTaskType(tr)));
        Map<WorkTaskType, Map<Integer, List<TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>>>> workTaskTypeMapGroupedSize = taskTypeListMap.entrySet()
                .stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().stream().collect(Collectors.groupingBy(TaskRequest::getEntryTokenSize))
                ));


    }

    private List<TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>> getAllTasks(WorkProjectSeriesFactory workProjectSeriesFactory) {

        List<TaskRequest<WorkProjectSeriesFactory, CycleWorkerGrouping>> taskRequests = new ArrayList<>();
        while (workProjectSeriesFactory.getMaxTaskBandwidth() > 0) {
            taskRequests.add(workProjectSeriesFactory.getLargestUnallocatedTask());
        }
        return taskRequests;
    }


    @Override
    public WorkerPoolManager<WorkProjectSeriesFactory, CycleWorkerGrouping> getWorkerPoolManager() {
        return null;
    }

}
