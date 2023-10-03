package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.Party.Individual.Student;
import com.futuredyme.Sandbox.YearGroup;

import java.util.List;
import java.util.Set;

public interface Groundworks {

    void initializeYearGroup(List<Student> studentsToAllocate, YearGroup yearGroup, List<Set<Course>> electiveChoices, int formGroupSize);
}
