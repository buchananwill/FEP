package com.futuredyme.EducationScheduling.BuildManager.ModularBuild.Boxes;

import com.futuredyme.EducationScheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Entities.Party.Party;

public interface PartyBoxCache {

    NoOverlapDomainBox getBox(Party owner);

}
