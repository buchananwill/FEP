package com.futuredyme.Scheduling.Build.Boxes;

import com.futuredyme.Scheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Entities.Party.Organization.Organization;

public interface PartyBoxCache {

    NoOverlapDomainBox getBox(Organization owner);

    Organization getOwner(NoOverlapDomainBox box);

}
