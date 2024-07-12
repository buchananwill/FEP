package com.futuredyme.Scheduling.DataAnalysis;

import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Scheduling.Work.Type.ResourceRequirementItem;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeResourceRequirement;

import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class ProviderRoleSuitabilityClassification extends AbstractBandwidthClassification<Party, WorkTaskType, Set<WorkTaskTypeResourceRequirement>> {

    private final Set<Party> setOfT;
    private final Set<WorkTaskType> setOfU;
    private final Set<WorkTaskTypeResourceRequirement> classificationReference;

    public ProviderRoleSuitabilityClassification(Set<Party> setOfT, Set<WorkTaskType> setOfU, Set<WorkTaskTypeResourceRequirement> classificationReference) {
        this.setOfT = setOfT;
        this.setOfU = setOfU;
        this.classificationReference = setOfU.stream().map(WorkTaskType::getWorkTaskTypeResourceRequirement).collect(Collectors.toSet());
    }

    public ProviderRoleSuitabilityClassification(Map.Entry<Map<WorkTaskType, Set<ResourceRequirementItem>>, Set<Party>> classificationEntry) {
        setOfT = classificationEntry.getValue();
        setOfU = Set.copyOf(classificationEntry.getKey().keySet());
        this.classificationReference = setOfU.stream().map(WorkTaskType::getWorkTaskTypeResourceRequirement).collect(Collectors.toSet());
    }

    @Override
    public Set<Party> getSetOfT() {
        return setOfT;
    }

    @Override
    public Set<WorkTaskTypeResourceRequirement> getClassificationReference() {
        return classificationReference;
    }

    @Override
    public Set<WorkTaskType> getSetOfU() {
        return setOfU;
    }
}
