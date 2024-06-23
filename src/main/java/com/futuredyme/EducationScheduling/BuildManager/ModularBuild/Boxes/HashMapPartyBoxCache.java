package com.futuredyme.EducationScheduling.BuildManager.ModularBuild.Boxes;

import com.futuredyme.EducationScheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Party.Party;

import java.util.HashMap;
import java.util.Map;

public class HashMapPartyBoxCache  implements PartyBoxCache{
    private final Map<Party, NoOverlapDomainBox> partyNoOverlapDomainBoxMap = new HashMap<>();
    private final BoxSupplier boxSupplier;

    public HashMapPartyBoxCache(BoxSupplier boxSupplier) {
        this.boxSupplier = boxSupplier;
    }

    @Override
    public NoOverlapDomainBox getBox(Organization owner) {
        return partyNoOverlapDomainBoxMap.computeIfAbsent(owner, k -> {
            NoOverlapDomainBox noOverlapDomainBox = boxSupplier.get();
            noOverlapDomainBox.setOwner(owner);
            return noOverlapDomainBox;
        });
    }

}
