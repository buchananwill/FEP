package com.futuredyme.Scheduling.DataAnalysis;

import com.futuredyme.Entities.Scheduling.Work.Type.ResourceRequirementItem;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeResourceRequirement;

import java.util.*;
import java.util.stream.Collectors;


public class WorkTaskTypeClassification<T> extends AbstractClassification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>> {
    private final Set<WorkTaskType> setOfT;
    private Map.Entry<Map<ResourceRequirementItem, Set<T>>, Set<WorkTaskType>> classificationEntry;
    private final Set<T> setOfU;
    private final Set<WorkTaskTypeResourceRequirement> classificationReference;

    public WorkTaskTypeClassification(Set<WorkTaskType> tSet, Set<T> uSet) {
        this.setOfT = tSet;
        this.setOfU = uSet;
        this.classificationReference = tSet.stream().map(WorkTaskType::getWorkTaskTypeResourceRequirement).filter(Objects::nonNull).collect(Collectors.toSet());
    }

    public WorkTaskTypeClassification(Map.Entry<Map<ResourceRequirementItem, Set<T>>, Set<WorkTaskType>> classificationEntry) {
        this.setOfT = Set.copyOf(classificationEntry.getValue());
        this.classificationEntry = classificationEntry;
        classificationReference = classificationEntry.getKey().keySet()
                .stream()
                .map(ResourceRequirementItem::getWorkTaskTypeResourceRequirement)
                .collect(Collectors.toSet());
        // if (list.size() > 1) throw new IllegalArgumentException("WorkTaskTypes must form a classification in reference to maximum a single WorkTaskTypeResourceRequirement. Found: " + list.size());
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

    public Set<T> getSetOfU() {
        return setOfU;
    }




}
