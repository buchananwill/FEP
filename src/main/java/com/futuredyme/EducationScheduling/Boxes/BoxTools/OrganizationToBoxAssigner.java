package com.futuredyme.EducationScheduling.Boxes.BoxTools;

import com.futuredyme.EducationScheduling.Boxes.MultiLayerCycleBox;
import com.futuredyme.Entities.Party.Organization.Organization;

public interface OrganizationToBoxAssigner {

    MultiLayerCycleBox assignBox(Organization organization);

}
