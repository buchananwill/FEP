package com.futuredyme.Scheduling.Build.Boxes;

import com.futuredyme.Dto.ScheduleBom.OrganizationWorkPlanDto;
import com.futuredyme.Scheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Entities.Party.Organization.Organization;

public interface PartyBoxCache {

    NoOverlapDomainBox getBox(OrganizationWorkPlanDto owner);

    OrganizationWorkPlanDto getOwner(NoOverlapDomainBox box);

}
