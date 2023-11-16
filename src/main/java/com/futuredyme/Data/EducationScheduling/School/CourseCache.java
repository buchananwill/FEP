package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.Services.ServiceProductType;

import java.util.List;
import java.util.Set;

public interface CourseCache {

    ServiceProductCycleSchema getCourse(ServiceProductType yearGroupProductCategory, String subjectName);

    Set<ServiceProductCycleSchema> getObligatoryCourses(ServiceProductType yearGroupProductCategory);

    int getTeachersPerSubject(ServiceProductCategory subject);

    Set<ServiceProductCycleSchema> getOptionalCourses(ServiceProductType yearGroupProductCategory);

    int getIndependentTutorGroupSize(ServiceProductType yearGroupProductCategory);

    List<Integer> getPermittedIntersectionFactors(ServiceProductType serviceProductGroup);

    int getElectivesPerStudent(ServiceProductType yearGroupProductCategory);

    List<Integer> getCarouselLessonAllocation(ServiceProductType yearGroupProductCategory);

    int getBandwidthLimit(ServiceProductType subject);

    Set<ServiceProductCategory> getAllSubjects();

    ServiceProductType getYearGroupProductCategory(int academicLevelValue);

    Set<ServiceProductCycleSchema> getAllCourses();

}
