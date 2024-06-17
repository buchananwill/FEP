package com.futuredyme.EducationScheduling.Boxes.BoxTools;

import com.futuredyme.EducationScheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Entities.Party.Organization.Organization;

public interface OrganizationToBoxAssigner {

    NoOverlapDomainBox assignBox(Organization organization);

}
