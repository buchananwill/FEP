package com.futuredyme.Scheduling.DataAnalysis;

import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.ResourceRequirementItem;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.WorkTaskTypeResourceRequirement;
import com.futuredyme.EntityViews.Asset.WorkTaskTypeToAssetClassificationSet;

import java.util.*;
import java.util.stream.Collectors;


public class WorkTaskTypeClassification<U> extends AbstractClassification<WorkTaskType, U, Set<WorkTaskTypeResourceRequirement>> {
    private final Set<WorkTaskType> setOfT;
    private Map.Entry<Map<ResourceRequirementItem, Set<U>>, Set<WorkTaskType>> classificationEntry;
    private final Set<U> setOfU;
    private final Set<WorkTaskTypeResourceRequirement> classificationReference;

    public WorkTaskTypeClassification(Set<WorkTaskType> tSet, Set<U> uSet) {
        this.setOfT = tSet;
        this.setOfU = uSet;
        this.classificationReference = tSet.stream().map(WorkTaskType::getWorkTaskTypeResourceRequirement).filter(Objects::nonNull).collect(Collectors.toSet());
    }

    public WorkTaskTypeClassification(Map.Entry<Map<ResourceRequirementItem, Set<U>>, Set<WorkTaskType>> classificationEntry) {
        this.setOfT = Set.copyOf(classificationEntry.getValue());
        this.classificationEntry = classificationEntry;
        classificationReference = classificationEntry.getKey().keySet()
                .stream()
                .map(ResourceRequirementItem::getWorkTaskTypeResourceRequirement)
                .collect(Collectors.toSet());
        setOfU = classificationEntry.getKey().values().stream()
                .flatMap(Collection::stream)
                .collect(Collectors.toSet());
    }

    public Set<WorkTaskType> getSetOfT() {
        return setOfT;
    }

    @Override
    public Set<WorkTaskTypeResourceRequirement> getClassificationReference() {
        return classificationReference;
    }

    public Set<U> getSetOfU() {
        return setOfU;
    }


    public static WorkTaskTypeClassification<Asset> asset(WorkTaskTypeToAssetClassificationSet workTaskTypeToAssetClassificationSet) {
        return new WorkTaskTypeClassification<>(
                workTaskTypeToAssetClassificationSet.getSetOfT(),
                workTaskTypeToAssetClassificationSet.getSetOfU()
        );
    }
}
