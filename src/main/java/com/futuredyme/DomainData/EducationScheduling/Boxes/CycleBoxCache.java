package com.futuredyme.DomainData.EducationScheduling.Boxes;

import com.futuredyme.DomainData.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.DomainData.EducationScheduling.Cycle.CycleWorkerGrouping;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ServicePartyRole;
import com.futuredyme.GenericData.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Algorithms.Tessellation.TessellationBox;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class CycleBoxCache implements CycleBoxRegistryReadOnly {
    private final Set<AbstractCycleBox> allBoxes = new HashSet<>();


    private final Map<KnowledgeLevel, MultiLayerCycleBox> yearGroupCycleBoxMap = new ConcurrentHashMap<>();

    private final Map<KnowledgeLevel, Set<MultiLayerCycleBox>> intersectingCycleBoxMap = new ConcurrentHashMap<>();

    private final Map<KnowledgeLevel, Set<MultiLayerCycleBox>> formGroupCycleBoxMap = new ConcurrentHashMap<>();

    private final Map<ServicePartyRole, SingleLayerCycleBox> personCycleBoxMap = new ConcurrentHashMap<ServicePartyRole, SingleLayerCycleBox>();
    @Override
    public Map<ServicePartyRole, SingleLayerCycleBox> getPersonBoxesMap() {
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
    public SingleLayerCycleBox getPersonBox(UserPartyRole person) {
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

    public void putIntersectingBoxes(KnowledgeLevel yearGroupProductCategory, List<MultiLayerCycleBox> intersectedCycleBoxList) {
        intersectingCycleBoxMap.computeIfAbsent(yearGroupProductCategory, k -> new HashSet<>()).addAll(intersectedCycleBoxList);
    }

    @Override
    public List<MultiLayerCycleBox> getIntersectingBoxes(KnowledgeLevel yearGroupProductCategory) {
        if (intersectingCycleBoxMap.get(yearGroupProductCategory)==null) return new ArrayList<>();
        return List.copyOf(intersectingCycleBoxMap.get(yearGroupProductCategory));
    }
}
