package com.futuredyme.Data.Domain.EducationScheduling.Boxes.BoxTools;

import com.futuredyme.Data.Domain.EducationScheduling.Boxes.AbstractCycleBox;
import com.futuredyme.Data.Domain.EducationScheduling.Boxes.MultiLayerCycleBox;
import com.futuredyme.Data.Domain.EducationScheduling.Boxes.SingleLayerCycleBox;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.CycleWorkerGrouping;
import com.futuredyme.Data.Generic.Roles.PartyRole;
import com.futuredyme.Data.Generic.Roles.UserRole;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Algorithms.Tessellation.TessellationBox;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class CycleBoxCache implements CycleBoxRegistryReadOnly, CycleBoxSource{
    private final Set<AbstractCycleBox> allBoxes = new HashSet<>();

    private final Map<KnowledgeLevel, MultiLayerCycleBox> yearGroupCycleBoxMap = new ConcurrentHashMap<>();

    private final Map<KnowledgeLevel, Set<MultiLayerCycleBox>> intersectingCycleBoxMap = new ConcurrentHashMap<>();

    private final Map<KnowledgeLevel, Set<MultiLayerCycleBox>> formGroupCycleBoxMap = new ConcurrentHashMap<>();

    private final Map<PartyRole, SingleLayerCycleBox> personCycleBoxMap = new ConcurrentHashMap<PartyRole, SingleLayerCycleBox>();
    private final Set<MultiLayerCycleBox> multiLayerCycleBoxes = new HashSet<>();

    private final List<MultiLayerCycleBox> allBoxList = new ArrayList<>();


    @Override
    public Map<PartyRole, SingleLayerCycleBox> getPersonBoxesMap() {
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



    @Nullable
    public SingleLayerCycleBox getPersonBox(UserRole person) {
        return personCycleBoxMap.get(person);
    }

    public void putPersonBox(SingleLayerCycleBox personCycleBox) {
        personCycleBoxMap.put(personCycleBox.getOwner(), personCycleBox);
    }

    @Override
    public List<MultiLayerCycleBox> getFormGroupBoxes(KnowledgeLevel knowledgeLevel) {
        return formGroupCycleBoxMap.get(knowledgeLevel).stream().toList();
    }

    public void putFormGroupBoxes(KnowledgeLevel serviceProductGroup, List<MultiLayerCycleBox> formGroupBoxes) {
        formGroupCycleBoxMap.computeIfAbsent(serviceProductGroup, k -> new HashSet<>()).addAll(formGroupBoxes);
    }



    @Override
    @Nullable
    public MultiLayerCycleBox getYearGroupBox(KnowledgeLevel serviceProductGroup) {
        return yearGroupCycleBoxMap.get(serviceProductGroup);
    }

    public void putYearGroupBox(KnowledgeLevel yearGroupProductCategory, MultiLayerCycleBox yearGroupBox) {
        yearGroupCycleBoxMap.put(yearGroupProductCategory, yearGroupBox);
    }

    public void putIntersectingBox(KnowledgeLevel yearGroupProductCategory, MultiLayerCycleBox intersectedCycleBox) {
        intersectingCycleBoxMap.computeIfAbsent(yearGroupProductCategory, k -> new HashSet<>()).add(intersectedCycleBox);
    }

    @Override
    public List<MultiLayerCycleBox> getIntersectingBoxes(KnowledgeLevel yearGroupProductCategory) {
        if (intersectingCycleBoxMap.get(yearGroupProductCategory)==null) return new ArrayList<>();
        return List.copyOf(intersectingCycleBoxMap.get(yearGroupProductCategory));
    }


    @Override
    public List<MultiLayerCycleBox> getAllBoxes() {
        return Collections.unmodifiableList(allBoxList);
    }

    public void addBox(MultiLayerCycleBox yearGroupBox) {
        if (!multiLayerCycleBoxes.contains(yearGroupBox)){
            multiLayerCycleBoxes.add(yearGroupBox);
            allBoxList.add(yearGroupBox);
        }
    }
}
