package com.futuredyme.Data.EducationScheduling.Boxes;

import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.Services.ServiceCategory;
import com.futuredyme.Data.HungarianAuction.Elements.Worker;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class CycleBoxCache implements CycleBoxRegistryReadOnly {
    private final Set<AbstractCycleBox> allBoxes = new HashSet<>();


    private final Map<ServiceCategory, MultiLayerCycleBox> yearGroupCycleBoxMap = new ConcurrentHashMap<ServiceCategory, MultiLayerCycleBox>();

    private final Map<ServiceCategory, Set<MultiLayerCycleBox>> intersectingCycleBoxMap = new ConcurrentHashMap<>();

    private final Map<ServiceCategory, Set<MultiLayerCycleBox>> formGroupCycleBoxMap = new ConcurrentHashMap<>();

    private final Map<UserPartyRole, SingleLayerCycleBox> personCycleBoxMap = new ConcurrentHashMap<UserPartyRole, SingleLayerCycleBox>();
    @Override
    public Map<UserPartyRole, SingleLayerCycleBox> getPersonBoxesMap() {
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
    public SingleLayerCycleBox getPersonBox(UserPartyRole person) {
        return personCycleBoxMap.get(person);
    }

    public void putPersonBox(SingleLayerCycleBox personCycleBox) {
        personCycleBoxMap.put(personCycleBox.getOwner(), personCycleBox);
    }

    @Override
    public List<MultiLayerCycleBox> getFormGroupBoxes(ServiceCategory serviceProductGroup) {
        return formGroupCycleBoxMap.get(serviceProductGroup).stream().toList();
    }

    public void putFormGroupBoxes(ServiceCategory serviceProductGroup, List<MultiLayerCycleBox> formGroupBoxes) {
        formGroupCycleBoxMap.computeIfAbsent(serviceProductGroup, k -> new HashSet<>()).addAll(formGroupBoxes);
    }



    @Override
    @Nullable
    public MultiLayerCycleBox getYearGroupBox(ServiceCategory serviceProductGroup) {
        return yearGroupCycleBoxMap.get(serviceProductGroup);
    }

    public void putYearGroupBox(ServiceCategory yearGroupProductCategory, MultiLayerCycleBox yearGroupBox) {
        yearGroupCycleBoxMap.put(yearGroupProductCategory, yearGroupBox);
    }

    public void putIntersectingBoxes(ServiceCategory yearGroupProductCategory, List<MultiLayerCycleBox> intersectedCycleBoxList) {
        intersectingCycleBoxMap.computeIfAbsent(yearGroupProductCategory, k -> new HashSet<>()).addAll(intersectedCycleBoxList);
    }

    @Override
    public List<MultiLayerCycleBox> getIntersectingBoxes(ServiceCategory yearGroupProductCategory) {
        if (intersectingCycleBoxMap.get(yearGroupProductCategory)==null) return new ArrayList<>();
        return List.copyOf(intersectingCycleBoxMap.get(yearGroupProductCategory));
    }
}
