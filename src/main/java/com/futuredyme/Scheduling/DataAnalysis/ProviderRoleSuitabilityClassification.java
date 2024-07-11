package com.futuredyme.Scheduling.DataAnalysis;

import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;

import java.util.Set;

public class ProviderRoleSuitabilityClassification extends AbstractBandwidthClassification<Party, WorkTaskType, ProviderRoleType> {

    @Override
    public Set<Party> getSetOfT() {
        return setOfT;
    }

    @Override
    public Set<WorkTaskType> getSetOfU() {
        return setOfU;
    }

    @Override
    public ProviderRoleType getClassificationReference() {
        return classificationReference;
    }

    private final Set<Party> setOfT;

    private final Set<WorkTaskType> setOfU;

    private final ProviderRoleType classificationReference;

    public ProviderRoleSuitabilityClassification(Set<Party> setOfT, Set<WorkTaskType> setOfU, ProviderRoleType classificationReference) {
        this.setOfT = setOfT;
        this.setOfU = setOfU;
        this.classificationReference = classificationReference;
    }
}
