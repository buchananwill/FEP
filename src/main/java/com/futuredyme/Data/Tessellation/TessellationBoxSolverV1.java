package com.futuredyme.Data.Tessellation;

import com.futuredyme.Data.EducationScheduling.Boxes.TessellationBox;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public abstract class TessellationBoxSolverV1<T> implements TessellationSolver<T>{

    protected final LinkedList<CanTessellate<T>> tessellationQueue = new LinkedList<>();

    protected final TreeSet<TessellationBox<T>> tessellationBoxTreeSet = new TreeSet<>();
    protected int tessellatedItemCounter;

    private int startingNumberOfPeriods;

    public TessellationBoxSolverV1() {

    }
    @Override
    @NotNull
    public Set<TessellationBox<T>> getTessellatedItems() {
        return new HashSet<>(tessellationBoxTreeSet);
    };

    public boolean solve(List<CanTessellate<T>> itemsToBeTessellated, int maxSizePerBox) {
        startingNumberOfPeriods = itemsToBeTessellated.stream().mapToInt(CanTessellate::getSize).sum();
        // Begin logic for solving Tessellation.
        tessellationQueue.addAll(itemsToBeTessellated);

        checkForMissingPeriods();

//        System.out.println("Tessellating " + tessellationQueue.size() + " items.");
        tessellationQueue.sort(this.getTessellatorComparator());

        tessellatedItemCounter = 0;

        while(!tessellationQueue.isEmpty()) {
            int queueSizeCheck;
            CanTessellate<T> nextCanTessellate = tessellationQueue.get(0);
            if (!insertNextItem(nextCanTessellate)) {
                queueSizeCheck = tessellationQueue.size();
                if (itemsToBeTessellated.size()-tessellatedItemCounter != queueSizeCheck)
                    throw new IllegalStateException("Where did the tessellate go?");
                checkForMissingPeriods();
                addMoreBoxes();
                queueSizeCheck = tessellationQueue.size();
                if (itemsToBeTessellated.size()-tessellatedItemCounter != queueSizeCheck)
                    throw new IllegalStateException("Where did the tessellate go?");
                checkForMissingPeriods();
            } else {
                tessellatedItemCounter++;
                queueSizeCheck = tessellationQueue.size();
                if (itemsToBeTessellated.size()-tessellatedItemCounter != queueSizeCheck)
                    throw new IllegalStateException("Where did the tessellate go?");
                checkForMissingPeriods();
            }
                if (itemsToBeTessellated.size()-tessellatedItemCounter != queueSizeCheck)
                    throw new IllegalStateException("Where did the tessellate go?");
                checkForMissingPeriods();
        }

//        System.out.println("Starting items count: " + itemsToBeTessellated.size());
//        System.out.println("Tessellated items count: " + tessellatedItemCounter);

        return true;
    }

    private void checkForMissingPeriods() {
        int currentNumberOfPeriodsInQueue = tessellationQueue.stream().mapToInt(CanTessellate::getSize).sum();
        int numberOfTessellatedPeriods = tessellationBoxTreeSet.stream()
                .map(TessellationBox::getContents)
                .mapToInt(set -> set.stream().mapToInt(CanTessellate::getSize).sum())
                .sum();
        if (startingNumberOfPeriods != currentNumberOfPeriodsInQueue + numberOfTessellatedPeriods)
            throw new IllegalStateException("Periods have disappeared.");
    }

    protected Comparator<CanTessellate<T>> getTessellatorComparator() {
        return (o1, o2) -> {
            if (o1.equals(o2)) return 0;
            int sizeComparison = o2.getSize() - o1.getSize();
            if (sizeComparison!=0) return sizeComparison;
            return Integer.compare(o1.hashCode(), o2.hashCode());
        };
        }

    protected boolean insertNextItem(CanTessellate<T> iCanTessellate) {
        Optional<TessellationBox<T>> suitableBox = tessellationBoxTreeSet.stream()
                .filter(tessellationBox -> !tessellationBox.excludes(iCanTessellate))
                .findFirst();
        checkForMissingPeriods();
        if (suitableBox.isPresent()) {
            TessellationBox<T> box = suitableBox.get();
            tessellationBoxTreeSet.remove(box);
            boolean tessellatorAdded = suitableBox.get().add(iCanTessellate);
            if (!tessellatorAdded) throw new IllegalStateException("Why didn't it add?");
            tessellationBoxTreeSet.add(box);
            tessellationQueue.removeFirst();
            checkForMissingPeriods();
            return true;
        } else return false;
    };


    private void addMoreBoxes(){
        List<CanTessellate<T>> itemNeededBox = new ArrayList<>();
        List<CanTessellate<T>> itemDidNotNeedBox = new ArrayList<>();
        int startingQueueSize = tessellationQueue.size();

        for (int i = 0, tessellationQueueSize = tessellationQueue.size(); i < tessellationQueueSize; i++) {
            CanTessellate<T> item = tessellationQueue.get(i);
            if (itemNeedsNewBox(item)) {
                itemNeededBox.add(item);
                createBox(item);
                tessellatedItemCounter++;
            } else {
                itemDidNotNeedBox.add(item);
            }
        }

        tessellationQueue.clear();
        tessellationQueue.addAll(itemDidNotNeedBox);

        if (itemNeededBox.size() + itemDidNotNeedBox.size() != startingQueueSize)
            throw new IllegalStateException("Why do they not match?");
    }


    private boolean itemNeedsNewBox(CanTessellate<T> iCanTessellate) {
       return tessellationBoxTreeSet.stream().allMatch(tessellationBox -> tessellationBox.excludes(iCanTessellate));
    }

    protected abstract void createBox(CanTessellate<T> iCanTessellate);
    }