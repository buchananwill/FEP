package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.Specific.Education.AcademicLevel;
import com.futuredyme.Data.EducationScheduling.Course.Course;
import com.futuredyme.Data.Generic.Party.Type.Person;

import java.util.List;
import java.util.Set;

public interface Groundworks {

    void initializeAcademicLevel(List<Person> personsToAllocate, AcademicLevel academicLevel, List<Set<Course>> electiveChoices, int formGroupSize);
}
