package com.futuredyme.Data.EducationScheduling.Boxes;

import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Tessellation.Boxes.TessellationBox;
import org.jetbrains.annotations.NotNull;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

public class CycleBoxRegistry{
    private final Set<TessellationBox<TimetablePeriod>> allBoxes = new HashSet<>();

    public int size() {
        return allBoxes.size();
    }

    public boolean isEmpty() {
        return allBoxes.isEmpty();
    }

    public boolean contains(TessellationBox<TimetablePeriod> o) {
        return allBoxes.contains(o);
    }

    public boolean add(TessellationBox<TimetablePeriod> tessellationBox) {
        return allBoxes.add(tessellationBox);
    }

    public boolean remove(TessellationBox<TimetablePeriod> tessellationBox) {
        return allBoxes.remove(tessellationBox);
    }

    public boolean addAll(@NotNull Collection<TessellationBox<TimetablePeriod>> tessellationBoxCollection) {
        return allBoxes.addAll(tessellationBoxCollection);
    }

    public void clear() {
        allBoxes.clear();
    }

    public boolean removeAll(@NotNull Collection<TessellationBox<TimetablePeriod>> tessellationBoxCollection) {
        return allBoxes.removeAll(tessellationBoxCollection);
    }

    public boolean retainAll(@NotNull Collection<TessellationBox<TimetablePeriod>> tessellationBoxCollection) {
        return allBoxes.retainAll(tessellationBoxCollection);
    }

    public boolean containsAll(@NotNull Collection<TessellationBox<TimetablePeriod>> tessellationBoxCollection) {
        return allBoxes.containsAll(tessellationBoxCollection);
    }
}
