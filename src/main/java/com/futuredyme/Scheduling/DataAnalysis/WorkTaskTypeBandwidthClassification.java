package com.futuredyme.Scheduling.DataAnalysis;

import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;

import java.util.Set;

public class WorkTaskTypeBandwidthClassification extends BandwidthClassification<WorkTaskType, Party, ProviderRoleType> {
    public WorkTaskTypeBandwidthClassification(Set<WorkTaskType> tTypeSet, Set<Party> uTypeSet, ProviderRoleType referenceTypeSet) {
        super(tTypeSet, uTypeSet, referenceTypeSet);
    }
}
