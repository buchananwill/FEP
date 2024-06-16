package com.futuredyme.EducationScheduling.Boxes.BoxTools;

import com.futuredyme.EducationScheduling.Boxes.AbstractCycleBox;
import com.futuredyme.EducationScheduling.Boxes.NoOverlapCycleBox;
import com.futuredyme.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.EducationScheduling.Cycle.CycleWorkerGrouping;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Algorithms.Tessellation.TessellationBox;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class CycleBoxCache implements CycleBoxRegistryReadOnly, CycleBoxSource{
    private final Set<AbstractCycleBox> allBoxes = new HashSet<>();

    private final Map<KnowledgeLevel, NoOverlapCycleBox> yearGroupCycleBoxMap = new ConcurrentHashMap<>();

    private final Map<KnowledgeLevel, Set<NoOverlapCycleBox>> intersectingCycleBoxMap = new ConcurrentHashMap<>();

    private final Map<KnowledgeLevel, Set<NoOverlapCycleBox>> formGroupCycleBoxMap = new ConcurrentHashMap<>();

    private final Set<NoOverlapCycleBox> noOverlapCycleBoxes = new HashSet<>();

    private final List<NoOverlapCycleBox> allBoxList = new ArrayList<>();





    public int size() {
        return allBoxes.size();
    }

    public boolean isEmpty() {
        return allBoxes.isEmpty();
    }

    public Set<AbstractCycleBox> getAllEntries() {
        return Collections.unmodifiableSet(allBoxes);
    }

    public boolean contains(TessellationBox<CycleFactory, CycleWorkerGrouping> o) {
        return allBoxes.contains(o);
    }

    public boolean addAll(@NotNull Collection<AbstractCycleBox> tessellationBoxCollection) {
        return allBoxes.addAll(tessellationBoxCollection);
    }

    @Override
    public boolean containsAll(@NotNull Collection<AbstractCycleBox> tessellationBoxCollection) {
        return allBoxes.containsAll(tessellationBoxCollection);
    }


    @Override
    public List<NoOverlapCycleBox> getFormGroupBoxes(KnowledgeLevel knowledgeLevel) {
        return formGroupCycleBoxMap.get(knowledgeLevel).stream().toList();
    }

    public void putFormGroupBoxes(KnowledgeLevel serviceProductGroup, List<NoOverlapCycleBox> formGroupBoxes) {
        formGroupCycleBoxMap.computeIfAbsent(serviceProductGroup, k -> new HashSet<>()).addAll(formGroupBoxes);
    }



    @Override
    @Nullable
    public NoOverlapCycleBox getYearGroupBox(KnowledgeLevel serviceProductGroup) {
        return yearGroupCycleBoxMap.get(serviceProductGroup);
    }

    public void putYearGroupBox(KnowledgeLevel yearGroupProductCategory, NoOverlapCycleBox yearGroupBox) {
        yearGroupCycleBoxMap.put(yearGroupProductCategory, yearGroupBox);
    }

    public void putIntersectingBox(KnowledgeLevel yearGroupProductCategory, NoOverlapCycleBox intersectedCycleBox) {
        intersectingCycleBoxMap.computeIfAbsent(yearGroupProductCategory, k -> new HashSet<>()).add(intersectedCycleBox);
    }

    @Override
    public List<NoOverlapCycleBox> getIntersectingBoxes(KnowledgeLevel yearGroupProductCategory) {
        if (intersectingCycleBoxMap.get(yearGroupProductCategory)==null) return new ArrayList<>();
        return List.copyOf(intersectingCycleBoxMap.get(yearGroupProductCategory));
    }


    @Override
    public List<NoOverlapCycleBox> getAllBoxes() {
        return Collections.unmodifiableList(allBoxList);
    }

    public void addBox(NoOverlapCycleBox yearGroupBox) {
        if (!noOverlapCycleBoxes.contains(yearGroupBox)){
            noOverlapCycleBoxes.add(yearGroupBox);
            allBoxList.add(yearGroupBox);
        }
    }
}
