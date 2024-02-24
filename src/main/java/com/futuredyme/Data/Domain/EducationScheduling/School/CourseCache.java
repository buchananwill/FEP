package com.futuredyme.Data.Domain.EducationScheduling.School;

import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;

import java.util.List;
import java.util.Set;

public interface CourseCache {

    WorkProjectSeriesSchema getCourse(KnowledgeLevel knowledgeLevel, String subjectName);

    Set<WorkProjectSeriesSchema> getObligatoryCourses(KnowledgeLevel knowledgeLevel);

    int getTeachersPerSubject(KnowledgeDomain subject);

    Set<WorkProjectSeriesSchema> getOptionalCourses(KnowledgeLevel knowledgeLevel);

    int getIndependentTutorGroupSize(KnowledgeLevel yearGroupProductCategory);

    List<Integer> getPermittedIntersectionFactors(KnowledgeLevel knowledgeLevel);

    int getElectivesPerStudent(KnowledgeLevel yearGroupProductCategory);

    List<Integer> getCarouselLessonAllocation(KnowledgeLevel yearGroupProductCategory);

    int getBandwidthLimit(WorkProjectSeriesSchema workProjectSeriesSchema);

    Set<KnowledgeDomain> getAllSubjects();

    KnowledgeLevel getKnowledgeLevel(int academicLevelValue);

    Set<WorkProjectSeriesSchema> getAllCourses();

}
