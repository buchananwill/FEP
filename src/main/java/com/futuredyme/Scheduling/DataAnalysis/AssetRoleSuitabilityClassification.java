package com.futuredyme.Scheduling.DataAnalysis;

import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.ResourceRequirementItem;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class AssetRoleSuitabilityClassification extends AbstractClassification<Asset, WorkTaskType, Set<ResourceRequirementItem>> {

    private final Set<Asset> setOfT;
    private final Set<WorkTaskType> setOfU;
    private final Set<ResourceRequirementItem> classificationReference;

    public AssetRoleSuitabilityClassification(Set<Asset> setOfT, Set<WorkTaskType> setOfU) {
        this.setOfT = setOfT;
        this.setOfU = setOfU;
        this.classificationReference = setOfU.stream().map(WorkTaskType::getResourceRequirementItems).flatMap(Collection::stream).collect(Collectors.toSet());
    }

    public AssetRoleSuitabilityClassification(Map.Entry<Map<WorkTaskType, Set<ResourceRequirementItem>>, Set<Asset>> classificationEntry) {
        setOfT = classificationEntry.getValue();
        setOfU = Set.copyOf(classificationEntry.getKey().keySet());
        this.classificationReference = setOfU.stream().map(WorkTaskType::getResourceRequirementItems).flatMap(Collection::stream).collect(Collectors.toSet());
    }

    @Override
    public Set<Asset> getSetOfT() {
        return setOfT;
    }

    @Override
    public Set<ResourceRequirementItem> getClassificationReference() {
        return classificationReference;
    }

    @Override
    public Set<WorkTaskType> getSetOfU() {
        return setOfU;
    }
}
