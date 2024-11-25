package com.futuredyme.Scheduling.Build.Boxes;

import com.futuredyme.Scheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Party.Party;

import java.util.HashMap;
import java.util.Map;

public class HashMapOrganizationBoxCache implements PartyBoxCache{
    private final Map<Organization, NoOverlapDomainBox> partyNoOverlapDomainBoxMap = new HashMap<>();
    private final Map<NoOverlapDomainBox, Organization> boxPartyHashMap = new HashMap<>();
    private final BoxSupplier boxSupplier;

    public HashMapOrganizationBoxCache(BoxSupplier boxSupplier) {
        this.boxSupplier = boxSupplier;
    }

    @Override
    public NoOverlapDomainBox getBox(Organization owner) {
        return partyNoOverlapDomainBoxMap.computeIfAbsent(owner, k -> {
            NoOverlapDomainBox noOverlapDomainBox = boxSupplier.get();
            boxPartyHashMap.put(noOverlapDomainBox, k);
            return noOverlapDomainBox;
        });
    }

    @Override
    public Organization getOwner(NoOverlapDomainBox box) {
        return boxPartyHashMap.get(box);
    }

}
