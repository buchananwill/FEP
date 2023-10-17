package com.futuredyme.Data.EducationScheduling.Boxes;

import com.futuredyme.Data.Specific.Education.AcademicLevel;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.HungarianAuction.Elements.Worker;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class CycleBoxCache implements CycleBoxRegistryReadOnly {
    private final Set<AbstractCycleBox> allBoxes = new HashSet<>();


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

    public Set<AbstractCycleBox> getAllEntries() {
        return Collections.unmodifiableSet(allBoxes);
    }

    public boolean contains(TessellationBox<Worker<CycleFactory>> o) {
        return allBoxes.contains(o);
    }

    public boolean addAll(@NotNull Collection<AbstractCycleBox> tessellationBoxCollection) {
        return allBoxes.addAll(tessellationBoxCollection);
    }

    @Override
    public boolean containsAll(@NotNull Collection<AbstractCycleBox> tessellationBoxCollection) {
        return allBoxes.containsAll(tessellationBoxCollection);
    }



    @Nullable
    public SingleLayerCycleBox getPersonBox(Person person) {
        return personCycleBoxMap.get(person);
    }

    public void putPersonBox(SingleLayerCycleBox personCycleBox) {
        personCycleBoxMap.put(personCycleBox.getOwner(), personCycleBox);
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
