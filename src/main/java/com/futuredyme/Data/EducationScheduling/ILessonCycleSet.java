package com.futuredyme.Data.EducationScheduling;

import java.util.List;

public interface ILessonCycleSet {
    boolean overlaps(LessonCycle lessonCycle);

    boolean add(LessonCycle lessonCycle);

    boolean addAll(List<LessonCycle> lessonCycleList);

    boolean remove(LessonCycle lessonCycle);

    List<LessonCycle> getAll();
}
