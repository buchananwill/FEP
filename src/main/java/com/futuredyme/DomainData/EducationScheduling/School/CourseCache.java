package com.futuredyme.DomainData.EducationScheduling.School;

import com.futuredyme.Generic.Data.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Generic.Data.ServiceScheduling.Schema.ServiceProductSeriesSchema;
import com.futuredyme.Generic.Data.Services.ProductTypeAttributes.KnowledgeLevel;

import java.util.List;
import java.util.Set;

public interface CourseCache {

    ServiceProductSeriesSchema getCourse(KnowledgeLevel knowledgeLevel, String subjectName);

    Set<ServiceProductSeriesSchema> getObligatoryCourses(KnowledgeLevel knowledgeLevel);

    int getTeachersPerSubject(KnowledgeDomain subject);

    Set<ServiceProductSeriesSchema> getOptionalCourses(KnowledgeLevel knowledgeLevel);

    int getIndependentTutorGroupSize(KnowledgeLevel yearGroupProductCategory);

    List<Integer> getPermittedIntersectionFactors(KnowledgeLevel knowledgeLevel);

    int getElectivesPerStudent(KnowledgeLevel yearGroupProductCategory);

    List<Integer> getCarouselLessonAllocation(KnowledgeLevel yearGroupProductCategory);

    int getBandwidthLimit(ServiceProductSeriesSchema serviceProductSeriesSchema);

    Set<KnowledgeDomain> getAllSubjects();

    KnowledgeLevel getKnowledgeLevel(int academicLevelValue);

    Set<ServiceProductSeriesSchema> getAllCourses();

}
