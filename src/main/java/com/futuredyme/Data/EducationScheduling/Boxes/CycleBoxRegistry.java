package com.futuredyme.Data.EducationScheduling.Boxes;

import com.futuredyme.Data.Education.AcademicLevel;
import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.HungarianAuction.Elements.Worker;
import com.futuredyme.Data.Party.Individual.Person;
import com.futuredyme.Data.Party.Individual.Student;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class CycleBoxRegistry implements CycleBoxRegistryReadOnly {
    private final Set<TessellationBox<Worker<CycleFactory>>> allBoxes = new HashSet<>();


    private final Map<AcademicLevel, MultiLayerCycleBox> yearGroupCycleBoxMap = new ConcurrentHashMap<>();

    private final Map<AcademicLevel, Set<MultiLayerCycleBox>> intersectingCycleBoxMap = new ConcurrentHashMap<>();

    private final Map<AcademicLevel, Set<MultiLayerCycleBox>> formGroupCycleBoxMap = new ConcurrentHashMap<>();

    private final Map<Person, SingleLayerCycleBox> personCycleBoxMap = new ConcurrentHashMap<>();
    @Override
    public Map<? extends Person, SingleLayerCycleBox> getPersonBoxesMap() {
        return Collections.unmodifiableMap(personCycleBoxMap);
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
        return personCycleBoxMap.get(student);
    }

    public void putStudentBox(SingleLayerCycleBox studentCycleBox) {
        personCycleBoxMap.put(studentCycleBox.getOwner(), studentCycleBox);
    }

    @Override
    public List<MultiLayerCycleBox> getFormGroupBoxes(AcademicLevel academicLevel) {
        return formGroupCycleBoxMap.get(academicLevel).stream().toList();
    }

    public void putFormGroupBoxes(AcademicLevel academicLevel, List<MultiLayerCycleBox> formGroupBoxes) {
        formGroupCycleBoxMap.computeIfAbsent(academicLevel, k -> new HashSet<>()).addAll(formGroupBoxes);
    }



    @Override
    @Nullable
    public MultiLayerCycleBox getYearGroupBox(AcademicLevel academicLevel) {
        return yearGroupCycleBoxMap.get(academicLevel);
    }

    public void putYearGroupBox(AcademicLevel academicLevel, MultiLayerCycleBox yearGroupBox) {
        yearGroupCycleBoxMap.put(academicLevel, yearGroupBox);
    }

    public void putIntersectingBoxes(AcademicLevel academicLevel, List<MultiLayerCycleBox> intersectedCycleBoxList) {
        intersectingCycleBoxMap.computeIfAbsent(academicLevel, k -> new HashSet<>()).addAll(intersectedCycleBoxList);
    }

    @Override
    public List<MultiLayerCycleBox> getIntersectingBoxes(AcademicLevel academicLevel) {
        if (intersectingCycleBoxMap.get(academicLevel)==null) return new ArrayList<>();
        return List.copyOf(intersectingCycleBoxMap.get(academicLevel));
    }
}
