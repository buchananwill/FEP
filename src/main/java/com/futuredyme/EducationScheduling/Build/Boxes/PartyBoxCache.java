package com.futuredyme.EducationScheduling.Build.Boxes;

import com.futuredyme.EducationScheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Entities.Party.Organization.Organization;

public interface PartyBoxCache {

    NoOverlapDomainBox getBox(Organization owner);

}
