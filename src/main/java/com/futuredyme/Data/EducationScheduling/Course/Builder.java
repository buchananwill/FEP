package com.futuredyme.Data.EducationScheduling.Course;

import com.futuredyme.Data.Specific.Education.Curriculum;
import com.futuredyme.Data.EducationScheduling.School.AllocationType;

import java.util.List;
import java.util.UUID;

public class Builder {
    private static final int DEFAULT_STUDENTS_PER_TEACHER = 30;
    private final Course course;

    public Builder(Curriculum curriculum) {
        this.course = new Course(curriculum);
        this.course.setStudentToTeacherRatio(DEFAULT_STUDENTS_PER_TEACHER);
        this.course.setCourseId(UUID.randomUUID());
    }

    public Builder setLessonTokens(List<Integer> tokens) {
        this.course.addSpanAllocations(tokens);
        return this;
    }

    public Builder setTeachersPerStudentBox(float studentsPerTeacher) {
        course.setStudentToTeacherRatio(studentsPerTeacher);
        return this;
    }

    public void setLessonBandwidth(int lessonBandwidth) {
        course.setLessonBandwidth(lessonBandwidth);
    }

    public Course build() {
        if (this.course.getCurriculum() == null) {
            throw new IllegalArgumentException("Curriculum must be set before building a Course");
        }
        if (this.course.getSpanAllocationsPerCycle() < 1) {
            throw new IllegalArgumentException("Period allocation must be at least one before building a Course");
        }
        int maxStudentsPerCycle;
        if (course.getAllocationType() == AllocationType.INDEPENDENT) {
            maxStudentsPerCycle = 300;
        } else {
            maxStudentsPerCycle = 300;
        }
        course.setMaximumPersonsPerCycle(maxStudentsPerCycle);

        course.setCourseDescription(course.getCurriculum() + " " + course.getSpanAllocationsPerCycle() + " periods per cycle as: " + course.getSpanAllocations());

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
