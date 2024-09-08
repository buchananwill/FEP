package com.futuredyme.Scheduling.DataAnalysis;

import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.ResourceRequirementItem;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class ProviderRoleSuitabilityClassification extends AbstractClassification<Party, WorkTaskType, Set<ResourceRequirementItem>> {

    private final Set<Party> setOfT;
    private final Set<WorkTaskType> setOfU;
    private final Set<ResourceRequirementItem> classificationReference;

    public ProviderRoleSuitabilityClassification(Set<Party> setOfT, Set<WorkTaskType> setOfU) {
        this.setOfT = setOfT;
        this.setOfU = setOfU;
        this.classificationReference = setOfU.stream().map(WorkTaskType::getResourceRequirementItems).flatMap(Collection::stream).collect(Collectors.toSet());
    }

    public ProviderRoleSuitabilityClassification(Map.Entry<Map<WorkTaskType, Set<ResourceRequirementItem>>, Set<Party>> classificationEntry) {
        setOfT = classificationEntry.getValue();
        setOfU = Set.copyOf(classificationEntry.getKey().keySet());
        this.classificationReference = setOfU.stream().map(WorkTaskType::getResourceRequirementItems).flatMap(Collection::stream).collect(Collectors.toSet());

    }

    @Override
    public Set<Party> getSetOfT() {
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
