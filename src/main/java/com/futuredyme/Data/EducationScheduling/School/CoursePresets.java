package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.Services.ServiceProductType;

import java.util.List;
import java.util.Set;

public interface CoursePresets {

    ServiceProductCycleSchema getCourse(ServiceProductCategory yearGroupProductCategory, String subjectName);

    Set<ServiceProductCycleSchema> getObligatoryCourses(ServiceProductCategory yearGroupProductCategory);

    int getTeachersPerSubject(ServiceProductCategory subject);

    Set<ServiceProductCycleSchema> getOptionalCourses(ServiceProductCategory yearGroupProductCategory);

    int getIndependentTutorGroupSize(ServiceProductCategory yearGroupProductCategory);

    List<Integer> getPermittedIntersectionFactors(ServiceProductCategory serviceProductGroup);

    int getElectivesPerStudent(ServiceProductCategory yearGroupProductCategory);

    List<Integer> getCarouselLessonAllocation(ServiceProductCategory yearGroupProductCategory);

    int getBandwidthLimit(ServiceProductCategory subject);

    Set<ServiceProductCategory> getAllSubjects();

    ServiceProductCategory getYearGroupProductCategory(int academicLevelValue);

    Set<ServiceProductCycleSchema> getAllCourses();

    ServiceProductType getSecondarySchoolTeaching();
}
