package com.futuredyme.Data.Education;

import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.EducationScheduling.School.AllocationType;
import com.futuredyme.Data.HungarianAuction.Elements.EntryToken;
import com.futuredyme.Data.HungarianAuction.Elements.TaskSource;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class Course {

    public AllocationType getAllocationType() {
        return allocationType;
    }

    public void setAllocationType(AllocationType allocationType) {
        this.allocationType = allocationType;
    }

    private AllocationType allocationType = AllocationType.INDEPENDENT;
    private float studentToTeacherRatio;
    private int maximumStudentsPerCycle;
    private final Curriculum curriculum;
    private final List<Integer> lessonsTokens = new ArrayList<>();

    public Course(Curriculum curriculum) {
        if (curriculum == null) {
            throw new IllegalArgumentException("Curriculum must be provided.");
        }
        this.curriculum = curriculum;
    }

    public Curriculum getCurriculum() {
        return curriculum;
    }

    public int getPeriodsPerCycle() {
        return lessonsTokens.stream().reduce(0, Integer::sum);
    }


    public List<EntryToken<CycleFactory>> getLessonsTokens(TaskSource<CycleFactory> tokenSource) {
        // Return a new list to prevent external modification
        return lessonsTokens.stream().map(size -> new EntryToken<CycleFactory>(size, tokenSource)).toList();
    }

    public void addLessonsTokens(List<Integer> lessonsTokens) {
        this.lessonsTokens.addAll(lessonsTokens); // Add the contents of the list to prevent external modification
        Collections.sort(this.lessonsTokens);
    }

    public String getDescription() {
        return curriculum + " delivered across " + getPeriodsPerCycle() + " periods per cycle with these spreads: " + lessonsTokens;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Course course)) return false;
        return Objects.equals(lessonsTokens, course.lessonsTokens) && Objects.equals(curriculum, course.curriculum);
    }

    @Override
    public int hashCode() {
        return Objects.hash(curriculum, lessonsTokens);
    }

    @Override
    public String toString() {
        return "Course{" +
                curriculum +
                ", lessonTokens=" + lessonsTokens +
                '}';
    }

    public float getStudentToTeacherRatio() {
        return studentToTeacherRatio;
    }

    public void setStudentToTeacherRatio(float studentToTeacherRatio) {
        this.studentToTeacherRatio = studentToTeacherRatio;
    }

    public int getMaximumStudentsPerCycle() {
        return maximumStudentsPerCycle;
    }

    public void setMaximumStudentsPerCycle(int maximumStudentsPerCycle) {
        this.maximumStudentsPerCycle = maximumStudentsPerCycle;
    }

    public static class Builder {
        private static final int DEFAULT_STUDENTS_PER_TEACHER = 30;
        private final Course course;

        public Builder(Curriculum curriculum) {
            this.course = new Course(curriculum);
            this.course.setStudentToTeacherRatio(DEFAULT_STUDENTS_PER_TEACHER);
        }

        public Builder setLessonTokens(List<Integer> tokens) {
            this.course.addLessonsTokens(tokens);
            return this;
        }

        public Builder setTeachersPerStudentBox(float studentsPerTeacher) {
            course.setStudentToTeacherRatio(studentsPerTeacher);
            return this;
        }

        public Course build() {
            if (this.course.getCurriculum() == null) {
                throw new IllegalArgumentException("Curriculum must be set before building a Course");
            }
            if (this.course.getPeriodsPerCycle() < 1) {
                throw new IllegalArgumentException("Period allocation must be at least one before building a Course");
            }
            int maxStudentsPerCycle;
            if (course.getAllocationType()==AllocationType.INDEPENDENT) {
                maxStudentsPerCycle = 120;
            } else {
                maxStudentsPerCycle = 200;
            }
            course.setMaximumStudentsPerCycle(maxStudentsPerCycle);

            return this.course;
        }


        public Curriculum getCurriculum() {
            return course.getCurriculum();
        }

        public Builder setAllocationType(AllocationType allocationType) {
            course.setAllocationType(allocationType);
            return this;
        }
    }
}
