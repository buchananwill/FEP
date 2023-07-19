package com.futuredyme.Data.EducationScheduling;

import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import com.futuredyme.Data.Education.*;
import com.futuredyme.Data.Interface.Teacher;
import com.futuredyme.Data.Scheduling.LessonTime;
import com.futuredyme.Data.Scheduling.TimetablePeriod;

public class BACKUP {
    private final Course course;
    private Teacher teacher;
    private final List<LessonTime> lessonTimes = new ArrayList<>();
    private int capacity = 0;
    private int enrollment = 0;

    public BACKUP(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course must be provided.");
        }
        this.course = course;
    }

    public int getCapacity() {
        return this.capacity;
    }

    public Course getCourse() {
        return this.course;
    }

    public int getVacancies() {
        return this.capacity - this.enrollment;
    }

    public int getEnrollmentCount() {
        return this.enrollment;
    }

    public List<TimetablePeriod> getPeriods() {
        List<TimetablePeriod> allPeriods = new ArrayList<>();
        for (LessonTime eachLessonTime : this.lessonTimes) {
            allPeriods.addAll(eachLessonTime.getTimetablePeriods());
        }
        return allPeriods;
    }

    public void incrementStudents() {
        if (this.enrollment == this.capacity) {
            throw new IllegalArgumentException("Enrollment not possible - lesson cycle is at capacity.");
        }
        this.enrollment++;
    }

    public void decrementStudents() {
        if (enrollment==0) {
            throw new IllegalArgumentException( this + " has no students. Cannot decrement.");
        }
        this.enrollment--;
    }


    public LocalTime getStartTime() {
        if (this.lessonTimes.isEmpty()) {
            return null;
        }
        return this.lessonTimes.get(0).getStartTime();
    }

    public LocalTime getEndTime() {
        if (this.lessonTimes.isEmpty()) {
            throw new IllegalArgumentException("Lesson Cycle currently doesn't have any periods assigned.");
        }
        return this.lessonTimes.get(this.lessonTimes.size() - 1).getEndTime();
    }

    public Duration getTotalDuration() {
        Duration totalDuration = Duration.ZERO;
        for (LessonTime eachLessonTime : this.lessonTimes) {
            totalDuration = totalDuration.plus(eachLessonTime.getTotalDuration());
        }
        return totalDuration;
    }

    public void getTimeEnclosure() {
        // Implementation required
    }

    public List<LessonTime> getAllLessons() {
        return new ArrayList<>(this.lessonTimes); // return copy of lessons list
    }

    public int getNumLessons() {
        return this.lessonTimes.size();
    }

    private LessonTime addLesson(LessonTime lessonTime) {
        this.lessonTimes.add(lessonTime);
        Collections.sort(lessonTimes);
        return lessonTime;
    }

    protected void setCapacity(int capacity) {
        if (capacity < 0) {
            throw new IllegalArgumentException("Invalid capacity - cannot be negative.");
        }
        this.capacity = capacity;
    }
}
