package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.Education.AcademicLevel;
import com.futuredyme.Data.Education.AcademicSubject;
import com.futuredyme.Data.Education.Course;
import com.futuredyme.Sandbox.YearGroup;

import java.util.List;
import java.util.Set;

public interface CoursePresets {
    Set<Course> getObligatoryCourses(YearGroup yearGroup);
    Set<Course> getOptionalCourses(YearGroup yearGroup);

    AcademicLevel getAcademicLevel(YearGroup yearGroup);

    int getIndependentTutorGroupSize(YearGroup yearGroup);

    List<Integer> getPermittedIntersectionFactors(YearGroup yearGroup);

    int getElectivesPerStudent(YearGroup yearGroup);

    List<Integer> getElectiveLessonAllocation(YearGroup yearGroup);

    int getBandwdithLimit(AcademicSubject subject);

    Set<AcademicSubject> getAllSubjects();
}
