package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductGroup;
import com.futuredyme.Data.Generic.ConceptualEntities.ConceptualAsset;
import com.futuredyme.Data.EducationScheduling.Course.ServiceProductCycleSchema;
import com.futuredyme.Sandbox.SubjectName;

import java.util.List;
import java.util.Set;

public interface CoursePresets {
    ServiceProductCycleSchema getCourse(ServiceProductGroup serviceProductGroup, SubjectName subjectName);

    Set<ServiceProductCycleSchema> getObligatoryCourses(ServiceProductGroup serviceProductGroup);
    Set<ServiceProductCycleSchema> getOptionalCourses(ServiceProductGroup serviceProductGroup);

    int getIndependentTutorGroupSize(ServiceProductGroup serviceProductGroup);

    List<Integer> getPermittedIntersectionFactors(ServiceProductGroup serviceProductGroup);

    int getElectivesPerStudent(ServiceProductGroup serviceProductGroup);

    List<Integer> getCarouselLessonAllocation(ServiceProductGroup serviceProductGroup);

    int getBandwdithLimit(ConceptualAsset subject);

    Set<ConceptualAsset> getAllSubjects();

    ServiceProductGroup getAcademicLevel(int academicLevelValue);

    Set<ServiceProductCycleSchema> getAllCourses();
}
