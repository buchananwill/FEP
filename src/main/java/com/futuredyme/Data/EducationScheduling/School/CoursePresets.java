package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductGroup;
import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductBasis;
import com.futuredyme.Data.EducationScheduling.Course.ServiceProductCycleSchema;
import com.futuredyme.Sandbox.SubjectName;

import java.util.List;
import java.util.Set;

public interface CoursePresets {
    ServiceProductCycleSchema getCourse(ServiceProductGroup serviceProductGroup, SubjectName subjectName);
    ServiceProductCycleSchema getCourse(ServiceProductGroup serviceProductGroup, String subjectName);

    Set<ServiceProductCycleSchema> getObligatoryCourses(ServiceProductGroup serviceProductGroup);
    Set<ServiceProductCycleSchema> getOptionalCourses(ServiceProductGroup serviceProductGroup);

    int getIndependentTutorGroupSize(ServiceProductGroup serviceProductGroup);

    List<Integer> getPermittedIntersectionFactors(ServiceProductGroup serviceProductGroup);

    int getElectivesPerStudent(ServiceProductGroup serviceProductGroup);

    List<Integer> getCarouselLessonAllocation(ServiceProductGroup serviceProductGroup);

    int getBandwdithLimit(ServiceProductBasis subject);

    Set<ServiceProductBasis> getAllSubjects();

    ServiceProductGroup getServiceProductGroup(int academicLevelValue);

    Set<ServiceProductCycleSchema> getAllCourses();

}
