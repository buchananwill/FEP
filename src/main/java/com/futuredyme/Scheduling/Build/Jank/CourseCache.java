package com.futuredyme.Scheduling.Build.Jank;

import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevel;

import java.util.Set;

public interface CourseCache {

    Set<WorkProjectSeriesSchema> getObligatoryCourses(KnowledgeLevel knowledgeLevel);

    Set<WorkProjectSeriesSchema> getOptionalCourses(KnowledgeLevel knowledgeLevel);

    KnowledgeLevel getKnowledgeLevel(int academicLevelValue);

    Set<WorkProjectSeriesSchema> getAllCourses();

}
