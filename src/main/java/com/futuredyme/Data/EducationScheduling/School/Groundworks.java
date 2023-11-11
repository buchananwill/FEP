package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.EducationScheduling.Carousel.Carousel;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.Services.ServiceProductCategory;

import java.util.List;

public interface Groundworks {

    void initializeAcademicLevel(List<UserPartyRole> usersToAllocate, ServiceProductCategory yearGroupProductCategory, List<Carousel> electiveChoices, int formGroupSize);
}
