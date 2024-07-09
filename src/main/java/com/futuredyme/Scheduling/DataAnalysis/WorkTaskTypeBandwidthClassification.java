package com.futuredyme.Scheduling.DataAnalysis;

import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;

import java.util.Set;


public class WorkTaskTypeBandwidthClassification extends AbstractBandwidthClassification<WorkTaskType, Party, ProviderRoleType> {
    private final Set<WorkTaskType> setOfT;
    private final Set<Party> setOfU;
    private final ProviderRoleType classificationReference;

    public WorkTaskTypeBandwidthClassification(Set<WorkTaskType> tSet, Set<Party> uSet, ProviderRoleType classificationReference) {
        this.setOfT = tSet;
        this.setOfU = uSet;
        this.classificationReference = classificationReference;
    }

    public Set<WorkTaskType> getSetOfT() {
        return setOfT;
    }

    @Override
    public ProviderRoleType getClassificationReference() {
        return classificationReference;
    }

    public Set<Party> getSetOfU() {
        return setOfU;
    }




}
