package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.Specific.Education.AcademicLevel;
import com.futuredyme.Data.EducationScheduling.Course.Course;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;

import java.util.List;

public interface Groundworks {

    void initializeAcademicLevel(List<Person> personsToAllocate, AcademicLevel academicLevel, List<List<Course>> electiveChoices, int formGroupSize);
}
