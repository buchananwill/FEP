package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.Generic.Services.ServiceCategory;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;

import java.util.List;
import java.util.Set;

public interface CourseCache {

    ServiceProductCycleSchema getCourse(ServiceCategory yearGroupProductCategory, String subjectName);

    Set<ServiceProductCycleSchema> getObligatoryCourses(ServiceCategory yearGroupProductCategory);

    int getTeachersPerSubject(ServiceCategory subject);

    Set<ServiceProductCycleSchema> getOptionalCourses(ServiceCategory yearGroupProductCategory);

    int getIndependentTutorGroupSize(ServiceCategory yearGroupProductCategory);

    List<Integer> getPermittedIntersectionFactors(ServiceCategory serviceProductGroup);

    int getElectivesPerStudent(ServiceCategory yearGroupProductCategory);

    List<Integer> getCarouselLessonAllocation(ServiceCategory yearGroupProductCategory);

    int getBandwidthLimit(ServiceProductCycleSchema serviceProductCycleSchema);

    Set<ServiceCategory> getAllSubjects();

    ServiceCategory getYearGroupServiceCategory(int academicLevelValue);

    Set<ServiceProductCycleSchema> getAllCourses();

}
