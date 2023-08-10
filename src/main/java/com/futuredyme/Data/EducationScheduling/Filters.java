package com.futuredyme.Data.EducationScheduling;

import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Data.Interface.Student;

public class Filters {
    public static boolean cycleContainsStudent(LessonCycle cycle, Student student) {
        return cycle.getEnrolledStudents().contains(student);
    }

}
