package com.futuredyme.EducationScheduling.Boxes.BoxTools;

import com.futuredyme.EducationScheduling.Boxes.NoOverlapCycleBox;
import com.futuredyme.Entities.Party.Organization.Organization;

public interface OrganizationToBoxAssigner {

    NoOverlapCycleBox assignBox(Organization organization);

}
