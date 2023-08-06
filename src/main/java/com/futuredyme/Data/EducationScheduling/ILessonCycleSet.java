package com.futuredyme.Data.EducationScheduling;

import java.util.Collection;
import java.util.List;
import java.util.Set;

public interface ILessonCycleSet {
    boolean overlaps(LessonCycle lessonCycle);

    boolean add(LessonCycle lessonCycle);

    boolean addAll(Collection<LessonCycle> lessonCycleList);

    boolean remove(LessonCycle lessonCycle);

    Set<LessonCycle> getAll();
}
