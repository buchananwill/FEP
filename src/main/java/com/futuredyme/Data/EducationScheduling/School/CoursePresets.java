package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.Specific.Education.AcademicLevel;
import com.futuredyme.Data.Specific.Education.AcademicSubject;
import com.futuredyme.Data.EducationScheduling.Course.Course;
import com.futuredyme.Sandbox.SubjectName;

import java.util.List;
import java.util.Set;

public interface CoursePresets {
    Course getCourse(AcademicLevel academicLevel, SubjectName subjectName);

    Set<Course> getObligatoryCourses(AcademicLevel academicLevel);
    Set<Course> getOptionalCourses(AcademicLevel academicLevel);

    int getIndependentTutorGroupSize(AcademicLevel academicLevel);

    List<Integer> getPermittedIntersectionFactors(AcademicLevel academicLevel);

    int getElectivesPerStudent(AcademicLevel academicLevel);

    List<Integer> getCarouselLessonAllocation(AcademicLevel academicLevel);

    int getBandwdithLimit(AcademicSubject subject);

    Set<AcademicSubject> getAllSubjects();

    AcademicLevel getAcademicLevel(int academicLevelValue);

    Set<Course> getAllCourses();
}
