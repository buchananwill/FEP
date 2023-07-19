package com.futuredyme.Data.EducationScheduling;

import com.futuredyme.Data.Interface.Student;
import com.futuredyme.Data.Scheduling.TimetablePeriod;

import java.time.Duration;

public class Filters {
    public static boolean cycleContainsStudent(LessonCycle cycle, Student student) {
        return cycle.getEnrolledStudents().contains(student);
    }

}
