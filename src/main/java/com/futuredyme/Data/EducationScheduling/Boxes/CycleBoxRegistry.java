package com.futuredyme.Data.EducationScheduling.Boxes;

import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.HungarianAuction.Elements.Worker;
import com.futuredyme.Data.Party.Individual.Person;
import com.futuredyme.Data.Party.Individual.Student;
import com.futuredyme.Sandbox.YearGroup;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class CycleBoxRegistry implements CycleBoxRegistryReadOnly {
    private final Set<TessellationBox<Worker<CycleFactory>>> allBoxes = new HashSet<>();


    private final Map<YearGroup, MultiLayerCycleBox> yearGroupCycleBoxMap = new ConcurrentHashMap<>();

    private final Map<YearGroup, Set<MultiLayerCycleBox>> intersectingCycleBoxMap = new ConcurrentHashMap<>();

    private final Map<YearGroup, Set<MultiLayerCycleBox>> formGroupCycleBoxMap = new ConcurrentHashMap<>();

    private final Map<Person, SingleLayerCycleBox> studentCycleBoxMap = new ConcurrentHashMap<Person, SingleLayerCycleBox>();
    @Override
    public Map<? extends Person, SingleLayerCycleBox> getPersonBoxesMap() {
        return Collections.unmodifiableMap(studentCycleBoxMap);
    }


    public int size() {
        return allBoxes.size();
    }

    public boolean isEmpty() {
        return allBoxes.isEmpty();
    }

    public Set<TessellationBox<Worker<CycleFactory>>> getAllEntries() {
        return Collections.unmodifiableSet(allBoxes);
    }

    public boolean contains(TessellationBox<Worker<CycleFactory>> o) {
        return allBoxes.contains(o);
    }

    public boolean addAll(@NotNull Collection<TessellationBox<Worker<CycleFactory>>> tessellationBoxCollection) {
        return allBoxes.addAll(tessellationBoxCollection);
    }

    @Override
    public boolean containsAll(@NotNull Collection<TessellationBox<Worker<CycleFactory>>> tessellationBoxCollection) {
        return allBoxes.containsAll(tessellationBoxCollection);
    }



    @Nullable
    public SingleLayerCycleBox getStudentBox(Student student) {
        return studentCycleBoxMap.get(student);
    }

    public void putStudentBox(SingleLayerCycleBox studentCycleBox) {
        studentCycleBoxMap.put(studentCycleBox.getOwner(), studentCycleBox);
    }

    @Override
    public List<MultiLayerCycleBox> getFormGroupBoxes(YearGroup yearGroup) {
        return formGroupCycleBoxMap.get(yearGroup).stream().toList();
    }

    public void putFormGroupBoxes(YearGroup yearGroup, List<MultiLayerCycleBox> formGroupBoxes) {
        formGroupCycleBoxMap.computeIfAbsent(yearGroup, k -> new HashSet<>()).addAll(formGroupBoxes);
    }



    @Override
    @Nullable
    public MultiLayerCycleBox getYearGroupBox(YearGroup yearGroup) {
        return yearGroupCycleBoxMap.get(yearGroup);
    }

    public void putYearGroupBox(YearGroup yearGroup, MultiLayerCycleBox yearGroupBox) {
        yearGroupCycleBoxMap.put(yearGroup, yearGroupBox);
    }

    public void putIntersectingBoxes(YearGroup yearGroup, List<MultiLayerCycleBox> intersectedCycleBoxList) {
        intersectingCycleBoxMap.computeIfAbsent(yearGroup, k -> new HashSet<>()).addAll(intersectedCycleBoxList);
    }

    @Override
    public List<MultiLayerCycleBox> getIntersectingBoxes(YearGroup yearGroup) {
        if (intersectingCycleBoxMap.get(yearGroup)==null) return new ArrayList<>();
        return List.copyOf(intersectingCycleBoxMap.get(yearGroup));
    }
}
