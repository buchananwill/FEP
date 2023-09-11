package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.EducationScheduling.Boxes.SingleLayerCycleBox;
import com.futuredyme.Data.People.Person;
import com.futuredyme.Data.People.Student;
import com.futuredyme.Sandbox.YearGroup;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface SchoolBuilderInterface {
    void buildYearGroup(List<Student> studentsToAllocate, YearGroup yearGroup, List<Set<Course>> electiveChoices, int formGroupSize);

    Map<? extends Person, SingleLayerCycleBox<? extends Person>> getPersonBoxesMap();
}
