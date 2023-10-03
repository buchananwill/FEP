package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.EducationScheduling.Boxes.SingleLayerCycleBox;
import com.futuredyme.Data.Party.Individual.Person;
import com.futuredyme.Data.Party.Individual.Student;
import com.futuredyme.Sandbox.YearGroup;

import java.util.List;
import java.util.Map;

public interface SchoolBuilderInterface {
    void allocateYearGroup(List<Student> studentsToAllocate, YearGroup yearGroup);

    Map<? extends Person, SingleLayerCycleBox> getPersonBoxesMap();
}
