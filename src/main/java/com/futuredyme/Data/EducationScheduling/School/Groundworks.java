package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.Generic.Services.ServiceProductGroup;
import com.futuredyme.Data.Generic.ServiceScheduling.ProductCycleSchema.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;

import java.util.List;

public interface Groundworks {

    void initializeAcademicLevel(List<Person> personsToAllocate, ServiceProductGroup serviceProductGroup, List<List<ServiceProductCycleSchema>> electiveChoices, int formGroupSize);
}
