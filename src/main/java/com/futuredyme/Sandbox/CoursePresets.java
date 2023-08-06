package com.futuredyme.Sandbox;

import com.futuredyme.Data.Education.AcademicLevel;
import com.futuredyme.Data.Education.Course;

import java.util.Set;

public interface CoursePresets {
    Set<Course> getObligatoryCourses(YearGroup yearGroup);
    Set<Course> getOptionalCourses(YearGroup yearGroup);

    AcademicLevel getAcademicLevel(YearGroup yearGroup);
}
