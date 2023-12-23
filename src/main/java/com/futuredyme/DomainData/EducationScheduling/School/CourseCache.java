package com.futuredyme.DomainData.EducationScheduling.School;

import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.GenericData.Schema.ServiceProductCycleSchema;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeLevel;

import java.util.List;
import java.util.Set;

public interface CourseCache {

    ServiceProductCycleSchema getCourse(KnowledgeLevel knowledgeLevel, String subjectName);

    Set<ServiceProductCycleSchema> getObligatoryCourses(KnowledgeLevel knowledgeLevel);

    int getTeachersPerSubject(KnowledgeDomain subject);

    Set<ServiceProductCycleSchema> getOptionalCourses(KnowledgeLevel knowledgeLevel);

    int getIndependentTutorGroupSize(KnowledgeLevel yearGroupProductCategory);

    List<Integer> getPermittedIntersectionFactors(KnowledgeLevel knowledgeLevel);

    int getElectivesPerStudent(KnowledgeLevel yearGroupProductCategory);

    List<Integer> getCarouselLessonAllocation(KnowledgeLevel yearGroupProductCategory);

    int getBandwidthLimit(ServiceProductCycleSchema serviceProductCycleSchema);

    Set<KnowledgeDomain> getAllSubjects();

    KnowledgeLevel getKnowledgeLevel(int academicLevelValue);

    Set<ServiceProductCycleSchema> getAllCourses();

}
