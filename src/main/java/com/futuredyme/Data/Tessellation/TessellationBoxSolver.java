package com.futuredyme.Data.Tessellation;

import com.futuredyme.Data.EducationScheduling.Boxes.TessellationBox;

import java.util.*;

public abstract class TessellationBoxSolver<T> {

    protected final LinkedList<CanTessellate<T>> tessellationQueue = new LinkedList<>();

    protected final TreeSet<TessellationBox<T>> tessellationBoxTreeSet = new TreeSet<>();

    public TessellationBoxSolver() {

    }
    public Set<TessellationBox<T>> getTessellatedItems() {
        return new HashSet<>(tessellationBoxTreeSet);
    };

    public boolean solve(Collection<CanTessellate<T>> itemsToBeTessellated) {
        // Begin logic for solving Tessellation.
        tessellationQueue.addAll(itemsToBeTessellated);
        tessellationQueue.sort(this.getTessellatorComparator());

        while(!tessellationQueue.isEmpty()) {
            CanTessellate<T> nextCanTessellate = tessellationQueue.pop();
            if (!insertNextItem(nextCanTessellate)) {
                tessellationQueue.push(nextCanTessellate);
                addMoreBoxes();
            }
        }
        return true;
    }

    protected Comparator<CanTessellate<T>> getTessellatorComparator() {
        return (o1, o2) -> {
                if (o1 != null && o2 != null){
                    return Integer.compare(o1.getSize(), o2.getSize());
                }
                else throw new IllegalArgumentException("Comparator must compare objects of type CanTessellate<U>");
            };
        }

    protected boolean insertNextItem(CanTessellate<T> iCanTessellate) {
        Optional<TessellationBox<T>> suitableBox = tessellationBoxTreeSet.stream()
                .filter(uTessellationBox -> !uTessellationBox.excludes(iCanTessellate))
                .findFirst();
        if (suitableBox.isPresent()) {
            TessellationBox<T> box = suitableBox.get();
            tessellationBoxTreeSet.remove(box);
            suitableBox.get().add(iCanTessellate);
            tessellationBoxTreeSet.add(box);
            return true;
        } else return false;
    };


    private void addMoreBoxes(){
        Set<CanTessellate<T>> itemsNeedingBoxes = new HashSet<>();

        tessellationQueue.forEach(item -> {
            if (itemNeedsNewBox(item)) {
                itemsNeedingBoxes.add(item);
                createBox(item);
            }
        });

        tessellationQueue.removeAll(itemsNeedingBoxes);
    }


    private boolean itemNeedsNewBox(CanTessellate<T> iCanTessellate) {
       return tessellationBoxTreeSet.stream().allMatch(tessellationBox -> tessellationBox.excludes(iCanTessellate));
    }

    protected abstract void createBox(CanTessellate<T> iCanTessellate);
    }