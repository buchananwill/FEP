package com.futuredyme.Data.Domain.EducationScheduling.BuildManager;

import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.KnowledgeLevel;

import java.util.List;
import java.util.Set;

public interface CourseCache extends WorkProjectSeriesSchemaBandwidthLimitSource {

    WorkProjectSeriesSchema getCourse(KnowledgeLevel knowledgeLevel, String subjectName);

    Set<WorkProjectSeriesSchema> getObligatoryCourses(KnowledgeLevel knowledgeLevel);

    int getTeachersPerSubject(KnowledgeDomain subject);

    Set<WorkProjectSeriesSchema> getOptionalCourses(KnowledgeLevel knowledgeLevel);

    List<Integer> getCarouselLessonAllocation(KnowledgeLevel yearGroupProductCategory);

    Set<KnowledgeDomain> getAllSubjects();

    KnowledgeLevel getKnowledgeLevel(int academicLevelValue);

    Set<WorkProjectSeriesSchema> getAllCourses();

}
