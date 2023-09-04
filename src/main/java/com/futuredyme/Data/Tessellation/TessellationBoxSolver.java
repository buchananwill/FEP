package com.futuredyme.Data.Tessellation;

import com.futuredyme.Data.EducationScheduling.Boxes.TessellationBox;

import java.util.*;

public abstract class TessellationBoxSolver<U extends Comparable<U>> {

    protected final LinkedList<CanTessellate<U>> tessellationQueue = new LinkedList<>();

    protected final TreeSet<TessellationBox<U>> tessellationBoxTreeSet = new TreeSet<>();

    public TessellationBoxSolver() {

    }
    public Set<TessellationBox<U>> getTessellatedItems() {
        return new HashSet<>(tessellationBoxTreeSet);
    };

    public boolean solve(Collection<CanTessellate<U>> itemsToBeTessellated) {
        // Begin logic for solving Tessellation.
        tessellationQueue.addAll(itemsToBeTessellated);
        tessellationQueue.sort(this.getTessellatorComparator());

        while(!tessellationQueue.isEmpty()) {
            CanTessellate<U> nextCanTessellate = tessellationQueue.pop();
            if (!insertNextItem(nextCanTessellate)) {
                tessellationQueue.push(nextCanTessellate);
                addMoreBoxes();
            }
        }
        return true;
    }

    protected Comparator<CanTessellate<U>> getTessellatorComparator() {
        return (o1, o2) -> {
                if (o1 != null && o2 != null){
                    return Integer.compare(o1.getSize(), o2.getSize());
                }
                else throw new IllegalArgumentException("Comparator must compare objects of type CanTessellate<U>");
            };
        }

    protected boolean insertNextItem(CanTessellate<U> iCanTessellate) {
        Optional<TessellationBox<U>> suitableBox = tessellationBoxTreeSet.stream()
                .filter(uTessellationBox -> uTessellationBox.couldInclude(iCanTessellate))
                .findFirst();
        if (suitableBox.isPresent()) {
            TessellationBox<U> box = suitableBox.get();
            tessellationBoxTreeSet.remove(box);
            suitableBox.get().add(iCanTessellate);
            tessellationBoxTreeSet.add(box);
            return true;
        } else return false;
    };


    private void addMoreBoxes(){
        Set<CanTessellate<U>> itemsNeedingBoxes = new HashSet<>();

        tessellationQueue.forEach(item -> {
            if (itemNeedsNewBox(item)) {
                itemsNeedingBoxes.add(item);
                createBox(item);
            }
        });

        tessellationQueue.removeAll(itemsNeedingBoxes);
    }


    private boolean itemNeedsNewBox(CanTessellate<U> iCanTessellate) {
       return tessellationBoxTreeSet.stream().allMatch(tessellationBox -> tessellationBox.excludes(iCanTessellate));
    }

    protected abstract void createBox(CanTessellate<U> iCanTessellate);
    }