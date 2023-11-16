package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.EducationScheduling.Boxes.CycleBoxRegistryReadOnly;
import com.futuredyme.Data.EducationScheduling.Boxes.MultiLayerCycleBox;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactoryRegistryReadOnly;
import com.futuredyme.Data.Generic.Services.ServiceProductType;
import com.futuredyme.Data.HungarianAuction.Elements.TaskBatch;
import com.futuredyme.Data.HungarianAuction.Elements.TaskRequest;

import java.util.*;

import static com.futuredyme.Sandbox.JuddCourseCacheFromDatabase.getYearGroupInt;

public class TaskQueueBuilder {
    private static final int ZERO_TOKEN_SIZE = 0;
    private static final int LONG_ALLOCATION_LIMIT = 8;
    private final CycleFactoryRegistryReadOnly cycleFactoryRegistryReadOnly;
    private final CycleBoxRegistryReadOnly cycleBoxRegistryReadOnly;
    private final Set<TaskBatch<CycleFactory>> taskBatchSortedSet;
    private final Map<TaskBatch<CycleFactory>, MultiLayerCycleBox> taskBatchMultiLayerCycleBoxMap = new HashMap<>();
    private final Map<TaskBatch<CycleFactory>, ServiceProductType> taskBatchYearGroupMap = new HashMap<TaskBatch<CycleFactory>, com.futuredyme.Data.Generic.Services.ServiceProductType>();


    public TaskQueueBuilder(CycleBoxRegistryReadOnly cycleBoxRegistryReadOnly, CycleFactoryRegistryReadOnly cycleFactoryRegistryReadOnly) {
        this.cycleBoxRegistryReadOnly = cycleBoxRegistryReadOnly;
        this.cycleFactoryRegistryReadOnly = cycleFactoryRegistryReadOnly;

        Comparator<TaskBatch<CycleFactory>> nesting = Comparator.comparing(TaskBatch::getDegreeOfNesting);
        Comparator<TaskBatch<CycleFactory>> yearGroup = (batch1, batch2) -> {
            ServiceProductType yearGroupProductCategory = taskBatchYearGroupMap.get(batch1);
            ServiceProductType yearGroupProductCategory2 = taskBatchYearGroupMap.get(batch2);
            return getYearGroupInt(yearGroupProductCategory) - getYearGroupInt(yearGroupProductCategory2);
        };
        Comparator<TaskBatch<CycleFactory>> boxID = (batch1, batch2) -> {
            MultiLayerCycleBox box1 = taskBatchMultiLayerCycleBoxMap.get(batch1);
            MultiLayerCycleBox box2 = taskBatchMultiLayerCycleBoxMap.get(batch2);
            if (box1!=null && box2 != null)
                return box1.getId() - box2.getId();
            else return 0;
        };
        Comparator<TaskBatch<CycleFactory>> taskLength = Comparator.comparing(TaskBatch::getTaskLength);
        Comparator<TaskBatch<CycleFactory>> size = Comparator.comparing(TaskBatch::size);
        Comparator<TaskBatch<CycleFactory>> totalBandwidth = Comparator.comparing(TaskBatch::getTotalTaskBandwidth);
        Comparator<TaskBatch<CycleFactory>> maxSingleTaskBandwidth = Comparator.comparing(TaskBatch::getMaxTaskBandwidth);
        Comparator<TaskBatch<CycleFactory>> batchID = Comparator.comparing(TaskBatch::hashCode);

        taskBatchSortedSet = new TreeSet<>(nesting // Least nesting first - i.e. the root of the allocation tree. #1
                .thenComparing(yearGroup) // #2
                .thenComparing(boxID) // #3
                .thenComparing(taskLength.reversed())  // Largest task lengths first. #4
                .thenComparing(size) // Batches with fewest tasks first, to keep the combinations suppressed. #5
                .thenComparing(maxSingleTaskBandwidth.reversed()) // Biggest single bandwidth task.
                .thenComparing(totalBandwidth.reversed()) // Bigger bandwidth first. #6
                .thenComparing(batchID)); // Tie breaker #7
    }

    public Deque<TaskBatch<CycleFactory>> getTaskBatchForwardsDeque() {
        return new ArrayDeque<>(taskBatchSortedSet);
    }

    public void addAcademicLevel(ServiceProductType yearGroupProductCategory) {
        List<MultiLayerCycleBox> allBoxes = new ArrayList<>();
        allBoxes.add(cycleBoxRegistryReadOnly.getYearGroupBox(yearGroupProductCategory));
        allBoxes.addAll(cycleBoxRegistryReadOnly.getIntersectingBoxes(yearGroupProductCategory));
        allBoxes.addAll(cycleBoxRegistryReadOnly.getFormGroupBoxes(yearGroupProductCategory));

        allBoxes.forEach(box -> this.retrieveCyclesAndQueueBatches(box, yearGroupProductCategory));
    }

    private void retrieveCyclesAndQueueBatches(MultiLayerCycleBox studentMultiLayerCycleBox, ServiceProductType serviceProductGroup) {
        List<? extends CycleFactory> factoriesForBox = this.cycleFactoryRegistryReadOnly.getFactories(studentMultiLayerCycleBox);

        if (factoriesForBox==null || factoriesForBox.isEmpty()) {
            return;
        }

        int degreeOfNesting = studentMultiLayerCycleBox.getDegreeOfNesting();

        while (true) {
            int currentTokenSize = factoriesForBox.stream().map(CycleFactory::getMaxUnallocatedTokenSize).max(Comparator.naturalOrder()).orElse(ZERO_TOKEN_SIZE);
            if (currentTokenSize == ZERO_TOKEN_SIZE) {
                return;
            }
            ;

            // Acquiring data to set up a new auction.
            List<? extends CycleFactory> factoriesMatchingThisTokenSize = factoriesForBox.stream()
                    .filter(cycleFactory -> cycleFactory.hasTokensOfSize(currentTokenSize))
                    .toList();

            List<TaskRequest<CycleFactory>> taskRequestList = new ArrayList<>();

            factoriesMatchingThisTokenSize.forEach(cycleFactory -> taskRequestList.add(cycleFactory.getTaskOfSize(currentTokenSize)));

            TaskBatch<CycleFactory> cycleFactoryTaskBatch = new TaskBatch<>(taskRequestList, degreeOfNesting, currentTokenSize);

            taskBatchYearGroupMap.put(cycleFactoryTaskBatch, serviceProductGroup);
            taskBatchMultiLayerCycleBoxMap.put(cycleFactoryTaskBatch, studentMultiLayerCycleBox);
            taskBatchSortedSet.add(cycleFactoryTaskBatch);
        }

    }

    public MultiLayerCycleBox getBoxForBatch(TaskBatch<CycleFactory> taskBatch) {
        return taskBatchMultiLayerCycleBoxMap.get(taskBatch);
    }

    public Map<TaskBatch<CycleFactory>, MultiLayerCycleBox> getBatchToBoxMap() {
        return  taskBatchMultiLayerCycleBoxMap;
    }


}

