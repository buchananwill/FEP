package com.futuredyme.Scheduling.DataAnalysis;

import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;

import java.util.Set;

public class ProviderRoleSuitabilityClassification extends BandwidthClassification<Party, WorkTaskType, ProviderRoleType> {

    public ProviderRoleSuitabilityClassification(Set<Party> tTypeSet, Set<WorkTaskType> uTypeSet, ProviderRoleType referenceType) {
        super(tTypeSet, uTypeSet, referenceType);
    }
}
