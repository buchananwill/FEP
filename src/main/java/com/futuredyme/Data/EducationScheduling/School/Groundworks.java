package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.Education.AcademicLevel;
import com.futuredyme.Data.EducationScheduling.Course.Course;
import com.futuredyme.Data.Party.Individual.Student;

import java.util.List;
import java.util.Set;

public interface Groundworks {

    void initializeAcademicLevel(List<Student> studentsToAllocate, AcademicLevel academicLevel, List<Set<Course>> electiveChoices, int formGroupSize);
}
