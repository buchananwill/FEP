package com.futuredyme.Data.Tessellation;

import com.futuredyme.Data.EducationScheduling.Boxes.TessellationBox;
import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskSource;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;

public abstract class TessellationBoxSolverV2<T extends TaskSource<T,W>, W extends WorkerGrouping<T,W>> implements TessellationSolver<T, W>{

    protected final LinkedList<CanTessellate<T,W>> tessellationQueue = new LinkedList<>();

    protected final Map<TessellationBox<T,W>, Set<CanTessellate<T,W>>> tessellationBoxSetMap = new HashMap<>();

    protected final Map<CanTessellate<T,W>, Set<CanTessellate<T,W>>> tessellatableCompatibilityMap = new HashMap<>();

    protected final Map<CanTessellate<T,W>, TessellationBox<T,W>> tessellatableBoxCompatibilityMap = new HashMap<>();

    protected int tessellatedItemCounter;

    private int startingNumberOfPeriods;

    public TessellationBoxSolverV2() {

    }
    @Override
    @NotNull
    public Set<TessellationBox<T,W>> getTessellatedItems() {
        HashSet<TessellationBox<T,W>> objects = new HashSet<>();
        Set<TessellationBox<T,W>> tessellationBoxes = tessellationBoxSetMap.keySet();
        if (!tessellationBoxes.isEmpty())
            objects.addAll(tessellationBoxes);
        return objects;
    };

    public boolean solve(List<CanTessellate<T,W>> itemsToBeTessellated, int maxSizePerBox) {
        clearDataCaches();

        tessellationQueue.addAll(itemsToBeTessellated);
        startingNumberOfPeriods = itemsToBeTessellated.stream().mapToInt(CanTessellate::getSize).sum();

        System.out.println("Number of periods needing tessellating: " + startingNumberOfPeriods);

        int minimumNumberOfBoxes = (int) Math.ceil((double) this.startingNumberOfPeriods / maxSizePerBox);

        System.out.println("Therefore minimum boxes: " + minimumNumberOfBoxes);

        for (int i = 0; i < minimumNumberOfBoxes; i++) {
            this.createBox();
        }

        createTessellatableCompatibilityMap();

        /* Two possible operations:

        1. Add a new box.
            Reasons:    a) A tessellatable isn't compatible with any existing boxes.
                        b) We are able to calculate that given the present compatibility map, we need more boxes.

        2. Add a tessellatable to a box.

        */

        // Begin logic for solving Tessellation.

        while (!tessellationQueue.isEmpty()) {
            // Sort the queue.
            tessellationQueue.sort(this.getTessellatorComparator());

            // Update the Box compatibility map
            updateBoxCompatibilityMap();

            // 1. Try to add the top member of the queue.
            CanTessellate<T,W> canTessellate = tessellationQueue.poll();

            boolean insertionSuccess = insertNextItem(canTessellate);

            // FAILURE:
                // a) Add a new box.
            if (!insertionSuccess) {
                tessellationQueue.push(canTessellate);
                createBox();
            }
        }

//        checkForMissingPeriods();

//        System.out.println("Tessellating " + tessellationQueue.size() + " items.");


        return true;
    }

    private void updateBoxCompatibilityMap() {
        for (Set<CanTessellate<T,W>> tessellatableSet : tessellationBoxSetMap.values()) {
            tessellatableSet.clear();
        }
        for (CanTessellate<T,W> tCanTessellate : tessellationQueue) {
            for (TessellationBox<T,W> tTessellationBox : tessellationBoxSetMap.keySet()) {
                if (!tTessellationBox.excludes(tCanTessellate)) tessellationBoxSetMap.get(tTessellationBox).add(tCanTessellate);
            }
        }
    }

    private void createTessellatableCompatibilityMap() {
        for (CanTessellate<T,W> tCanTessellate : tessellationQueue) {
            Set<CanTessellate<T,W>> compatibilitySet = tessellationQueue.stream().filter(otherTessellatable -> !tCanTessellate.overlaps(otherTessellatable)).collect(Collectors.toSet());
            tessellatableCompatibilityMap.put(tCanTessellate, compatibilitySet);
        }
    }

    private void clearDataCaches() {
        this.tessellationQueue.clear();
        this.tessellationBoxSetMap.clear();
        this.tessellatableCompatibilityMap.clear();
        this.tessellatableBoxCompatibilityMap.clear();
    }

    private void checkForMissingPeriods() {
        int currentNumberOfPeriodsInQueue = tessellationQueue.stream().mapToInt(CanTessellate::getSize).sum();
        int numberOfTessellatedPeriods = tessellationBoxSetMap.keySet().stream()
                .map(TessellationBox::getContents)
                .mapToInt(set -> set.stream().mapToInt(CanTessellate::getSize).sum())
                .sum();
        if (startingNumberOfPeriods != currentNumberOfPeriodsInQueue + numberOfTessellatedPeriods)
            throw new IllegalStateException("Periods have disappeared.");
    }

    protected Comparator<CanTessellate<T,W>> getTessellatorComparator() {
        return (o1, o2) -> {
            if (o1.equals(o2)) return 0;
            // Box compatibility count
            int compatibleBoxCount1 = (int) tessellationBoxSetMap.keySet().stream().filter(tTessellationBox -> !tTessellationBox.excludes(o1)).count();
            int compatibleBoxCount2 = (int) tessellationBoxSetMap.keySet().stream().filter(tTessellationBox -> !tTessellationBox.excludes(o2)).count();
            if (compatibleBoxCount1 != compatibleBoxCount2) return compatibleBoxCount1 - compatibleBoxCount2;
            // Tessellatable compatibility count
            int o1compatibilityCount = (int) tessellatableCompatibilityMap.get(o1).stream().filter(tessellationQueue::contains).count();
            int o2compatibilityCount = (int) tessellatableCompatibilityMap.get(o2).stream().filter(tessellationQueue::contains).count();
            if (o1compatibilityCount != o2compatibilityCount) return o1compatibilityCount - o2compatibilityCount;
            // Size
            int sizeComparison = o2.getSize() - o1.getSize();
            if (sizeComparison!=0) return sizeComparison;
            // Tie breaker to avoid false-equivalence
            return Integer.compare(o1.hashCode(), o2.hashCode());
        };
        }

    protected boolean insertNextItem(CanTessellate<T,W> iCanTessellate) {
        Optional<TessellationBox<T,W>> suitableBox = tessellationBoxSetMap.keySet().stream()
                .filter(tessellationBox -> !tessellationBox.excludes(iCanTessellate))
                // Look for the compatible box with the least compatibility.
                .min((tBox1, tBox2) -> tessellationBoxSetMap.get(tBox1).size() - tessellationBoxSetMap.get(tBox2).size());

//        checkForMissingPeriods();

        if (suitableBox.isPresent()) {
            TessellationBox<T,W> box = suitableBox.get();
            boolean tessellatorAdded = box.add(iCanTessellate);
            if (!tessellatorAdded) throw new IllegalStateException("Why didn't it add?");
            checkForMissingPeriods();
            return true;
        } else return false;
    };


    private void addAnotherBox(){
        List<CanTessellate<T,W>> itemNeededBox = new ArrayList<>();
        List<CanTessellate<T,W>> itemDidNotNeedBox = new ArrayList<>();
        int startingQueueSize = tessellationQueue.size();
        List<TessellationBox<T,W>> listOfNewBoxes = new ArrayList<>();

        for (int i = 0, tessellationQueueSize = tessellationQueue.size(); i < tessellationQueueSize; i++) {
            CanTessellate<T,W> item = tessellationQueue.get(i);
            if (itemNeedsNewBox(item)) {
                itemNeededBox.add(item);
                listOfNewBoxes.add(createBox());
            } else {
                itemDidNotNeedBox.add(item);
            }
        }

        listOfNewBoxes.forEach(this::collectCompatibleTessellates);

        if (itemNeededBox.size() + itemDidNotNeedBox.size() != startingQueueSize)
            throw new IllegalStateException("Why do they not match?");
    }

    private void collectCompatibleTessellates(TessellationBox<T,W> box) {
        Set<CanTessellate<T,W>> compatibleTessellationSet = tessellationBoxSetMap.get(box);
        for (CanTessellate<T,W> tCanTessellate : tessellationQueue) {
            if (!box.excludes(tCanTessellate)) compatibleTessellationSet.add(tCanTessellate);
        }

    }


    private boolean itemNeedsNewBox(CanTessellate<T,W> iCanTessellate) {
       return tessellationBoxSetMap.keySet().stream().allMatch(tessellationBox -> tessellationBox.excludes(iCanTessellate));
    }

    protected abstract TessellationBox<T,W> createBox();
    }