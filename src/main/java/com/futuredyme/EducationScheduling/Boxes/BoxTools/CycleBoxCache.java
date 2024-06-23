package com.futuredyme.EducationScheduling.Boxes.BoxTools;

import com.futuredyme.EducationScheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.WorkProjectSeriesFactory;
import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.CycleWorkerGrouping;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Algorithms.Tessellation.TessellationBox;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class CycleBoxCache implements CycleBoxRegistryReadOnly, CycleBoxSource{
    private final Set<NoOverlapDomainBox> allBoxes = new HashSet<>();

    private final Map<KnowledgeLevel, NoOverlapDomainBox> yearGroupCycleBoxMap = new ConcurrentHashMap<>();

    private final Map<KnowledgeLevel, Set<NoOverlapDomainBox>> intersectingCycleBoxMap = new ConcurrentHashMap<>();

    private final Map<KnowledgeLevel, Set<NoOverlapDomainBox>> formGroupCycleBoxMap = new ConcurrentHashMap<>();

    private final Set<NoOverlapDomainBox> noOverlapDomainBoxes = new HashSet<>();

    private final List<NoOverlapDomainBox> allBoxList = new ArrayList<>();





    public int size() {
        return allBoxes.size();
    }

    public boolean isEmpty() {
        return allBoxes.isEmpty();
    }

    public Set<NoOverlapDomainBox> getAllEntries() {
        return Collections.unmodifiableSet(allBoxes);
    }

    public boolean contains(TessellationBox<WorkProjectSeriesFactory, CycleWorkerGrouping> o) {
        return allBoxes.contains(o);
    }

    public boolean addAll(@NotNull Collection<NoOverlapDomainBox> tessellationBoxCollection) {
        return allBoxes.addAll(tessellationBoxCollection);
    }

    @Override
    public boolean containsAll(@NotNull Collection<NoOverlapDomainBox> tessellationBoxCollection) {
        return allBoxes.containsAll(tessellationBoxCollection);
    }


    @Override
    public List<NoOverlapDomainBox> getFormGroupBoxes(KnowledgeLevel knowledgeLevel) {
        return formGroupCycleBoxMap.get(knowledgeLevel).stream().toList();
    }

    public void putFormGroupBoxes(KnowledgeLevel serviceProductGroup, List<NoOverlapDomainBox> formGroupBoxes) {
        formGroupCycleBoxMap.computeIfAbsent(serviceProductGroup, k -> new HashSet<>()).addAll(formGroupBoxes);
    }



    @Override
    @Nullable
    public NoOverlapDomainBox getYearGroupBox(KnowledgeLevel serviceProductGroup) {
        return yearGroupCycleBoxMap.get(serviceProductGroup);
    }

    public void putYearGroupBox(KnowledgeLevel yearGroupProductCategory, NoOverlapDomainBox yearGroupBox) {
        yearGroupCycleBoxMap.put(yearGroupProductCategory, yearGroupBox);
    }

    public void putIntersectingBox(KnowledgeLevel yearGroupProductCategory, NoOverlapDomainBox intersectedCycleBox) {
        intersectingCycleBoxMap.computeIfAbsent(yearGroupProductCategory, k -> new HashSet<>()).add(intersectedCycleBox);
    }

    @Override
    public List<NoOverlapDomainBox> getIntersectingBoxes(KnowledgeLevel yearGroupProductCategory) {
        if (intersectingCycleBoxMap.get(yearGroupProductCategory)==null) return new ArrayList<>();
        return List.copyOf(intersectingCycleBoxMap.get(yearGroupProductCategory));
    }


    @Override
    public List<NoOverlapDomainBox> getAllBoxes() {
        return Collections.unmodifiableList(allBoxList);
    }

    public void addBox(NoOverlapDomainBox yearGroupBox) {
        if (!noOverlapDomainBoxes.contains(yearGroupBox)){
            noOverlapDomainBoxes.add(yearGroupBox);
            allBoxList.add(yearGroupBox);
        }
    }
}
