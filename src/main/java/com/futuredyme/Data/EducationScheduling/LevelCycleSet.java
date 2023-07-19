package com.futuredyme.Data.EducationScheduling;

import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.Education.Curriculum;
import com.futuredyme.Data.Education.Level;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

abstract public class LevelCycleSet extends LessonCycleSet<com.futuredyme.Data.Education.Level> {

    private final com.futuredyme.Data.Education.Level Level;

    public LevelCycleSet(com.futuredyme.Data.Education.Level level) {
        Level = level;
    }

    @Override
    public boolean overlaps(LessonCycle lessonCycle) {
        if (lessonCycle.getCourse().getCurriculum().level().equals(Level))
            return super.overlaps(lessonCycle);
        else return false;
    }

    @Override
    public boolean add(LessonCycle lessonCycle) {
        if (lessonCycle.getCourse().getCurriculum().level().equals(Level))
            return super.add(lessonCycle);
        else return false;
    }

    @Override
    public boolean addAll(List<LessonCycle> lessonCycleList) {
        for (LessonCycle cycle :
                lessonCycleList) {
            this.add(cycle);
        }
        return true;
    }

    @Override
    public boolean remove(LessonCycle lessonCycle) {
        return super.remove(lessonCycle);
    }

    public Set<Curriculum> getCurriculums(){
        return super.lessonCycles.stream()
                .map(LessonCycle::getCourse)
                .map(Course::getCurriculum)
                .collect(Collectors.toSet());
    }
}
