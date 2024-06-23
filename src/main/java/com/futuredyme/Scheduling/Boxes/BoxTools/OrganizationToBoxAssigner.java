package com.futuredyme.Scheduling.Boxes.BoxTools;

import com.futuredyme.Scheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Entities.Party.Organization.Organization;

public interface OrganizationToBoxAssigner {

    NoOverlapDomainBox assignBox(Organization organization);

}
