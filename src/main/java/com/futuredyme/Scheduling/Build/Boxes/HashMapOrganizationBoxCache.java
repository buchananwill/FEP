package com.futuredyme.Scheduling.Build.Boxes;

import com.futuredyme.Dto.ScheduleBom.OrganizationWorkPlanDto;
import com.futuredyme.EntityViews.Party.OrganizationWorkPlan;
import com.futuredyme.Scheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Party.Party;

import java.util.HashMap;
import java.util.Map;

public class HashMapOrganizationBoxCache implements PartyBoxCache{
    private final Map<OrganizationWorkPlanDto, NoOverlapDomainBox> partyNoOverlapDomainBoxMap = new HashMap<>();
    private final Map<NoOverlapDomainBox, OrganizationWorkPlanDto> boxPartyHashMap = new HashMap<>();
    private final BoxSupplier boxSupplier;

    public HashMapOrganizationBoxCache(BoxSupplier boxSupplier) {
        this.boxSupplier = boxSupplier;
    }

    @Override
    public NoOverlapDomainBox getBox(OrganizationWorkPlanDto owner) {
        return partyNoOverlapDomainBoxMap.computeIfAbsent(owner, k -> {
            NoOverlapDomainBox noOverlapDomainBox = boxSupplier.get();
            boxPartyHashMap.put(noOverlapDomainBox, k);
            return noOverlapDomainBox;
        });
    }

    @Override
    public OrganizationWorkPlanDto getOwner(NoOverlapDomainBox box) {
        return boxPartyHashMap.get(box);
    }

}
