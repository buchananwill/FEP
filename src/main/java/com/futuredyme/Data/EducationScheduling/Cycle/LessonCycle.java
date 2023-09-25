package com.futuredyme.Data.EducationScheduling.Cycle;


import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.Education.AcademicSubject;
import com.futuredyme.Data.HungarianAuction.Elements.Worker;
import com.futuredyme.Data.People.Student;
import com.futuredyme.Data.People.Teacher;
import com.futuredyme.Data.Scheduling.LessonTime;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Tessellation.CanTessellate;

import java.time.Duration;
import java.util.*;
import java.util.stream.Stream;

import static com.futuredyme.Data.Scheduling.Timetable.SECONDS_IN_A_DAY;

public class LessonCycle implements CanTessellate<CycleFactory>{
    private static final SubjectSpecificCounters subjectIdentifier = SubjectSpecificCounters.getInstance();
    final Course course;

    public int getId() {
        return id;
    }

    final int id;
    private final List<Teacher> teachersList = new ArrayList<>();
    private final Set<LessonTime> lessonTimes = new HashSet<>();
    private final Set<Student> enrolledStudents = new HashSet<>();
    Set<TimetablePeriod> allPeriods = new HashSet<>();
    private boolean buildStatus = false;

    public LessonCycle(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course must be provided.");
        }
        this.course = course;
        this.id = subjectIdentifier.getNextID(course.getCurriculum().academicSubject());
    }

    public void setBuildStatus(boolean buildStatus) {
        this.buildStatus = buildStatus;
    }

    public int getRequiredTeachersNumber() {
        float lessonBandwidth = (float) course.getLessonBandwidth();

        return (int) Math.max(lessonBandwidth, Math.ceil(enrolledStudents.size() / course.getStudentToTeacherRatio()));
    }

    public Set<Student> getEnrolledStudents() {
        return new HashSet<>(enrolledStudents);
    }

    public Course getCourse() {
        return this.course;
    }

    public int getEnrollmentCount() {
        return enrolledStudents.size();
    }

    public Stream<TimetablePeriod> stream() {
        return allPeriods.stream();
    }

    public void enrollStudent(Student student) {
        if (getVacancies()==0) {
            throw new IllegalArgumentException("Enrollment not possible - lesson cycle is at capacity.");
        }
        enrolledStudents.add(student);
    }

    public int getVacancies() {
        return getStudentCapacity() - enrolledStudents.size();
    }

    public int getStudentCapacity() {
        return course.getMaximumStudentsPerCycle();
    }

    public void removeStudent(Student student) {
        enrolledStudents.remove(student);
    }

    public long getStartTime() {
        if (this.lessonTimes.isEmpty()) {
            throw new IllegalArgumentException("Cannot get start time of empty lesson cycle.");
        }
        TimetablePeriod firstPeriod = getPeriodsList().get(0);
        int startTimeSeconds = firstPeriod.getStartTime().toSecondOfDay();
        int daysToSeconds = (firstPeriod.getZeroIndexedCycleDay()) * SECONDS_IN_A_DAY;
        return (long) startTimeSeconds + daysToSeconds;

    }

    public List<TimetablePeriod> getPeriodsList() {
    List<TimetablePeriod> timetablePeriodList = new ArrayList<>(allPeriods);
    timetablePeriodList.sort(Comparator.naturalOrder());
        return timetablePeriodList;

    }

    public long getEndTime() {
        if (this.lessonTimes.isEmpty()) {
            throw new IllegalArgumentException("Cannot get start time of empty lesson cycle.");
        }

        TimetablePeriod lastPeriod = getPeriodsList().get(getPeriodsList().size()-1);
        int endTimeSeconds = lastPeriod.getEndTime().toSecondOfDay();
        int daysToSeconds = (lastPeriod.getZeroIndexedCycleDay()) * SECONDS_IN_A_DAY;
        return (long) endTimeSeconds + daysToSeconds;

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

    public Set<LessonTime> getAllLessons() {
        return new HashSet<>(lessonTimes);
    }

    public int getNumLessons() {
        return this.lessonTimes.size();
    }

    public boolean addLesson(LessonTime lessonTime) {
        if (lessonTime.streamPeriods().anyMatch(allPeriods::contains)) return false;
        this.lessonTimes.add(lessonTime);
        this.allPeriods = new HashSet<>(
                lessonTimes.stream()
                        .flatMap(LessonTime::streamPeriods)
                        .toList());
        return true;
    }

    public boolean removeLesson(LessonTime lessonTime) {
        boolean stateChange = this.lessonTimes.remove(lessonTime);
        if (stateChange) {
            Set<TimetablePeriod> updatedPeriods = new HashSet<>(allPeriods);
            lessonTime.getTimetablePeriods().forEach(updatedPeriods::remove);
            this.allPeriods = updatedPeriods;
        }
        return stateChange;
    }

    @Override
    public Set<Worker<CycleFactory>> getShape() {
        return new HashSet<>(allPeriods);
    }

    @Override
    public int getSize() {
        return getNumPeriods();
    }

    public int getNumPeriods() {
        return allPeriods.size();
    }

    @Override
    public boolean isIncomplete() {
        return !this.buildStatus;
    }

    /**
     *  ID-number based identity
     *  TODO refactor to use CycleFactories as proxy for Cycle until the Cycle is complete.
     */
    @Override
    public int hashCode() {
        return Objects.hash(getSubject(), id);
    }

    public AcademicSubject getSubject() {
        return course.getCurriculum().academicSubject();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass())
            return false;
        LessonCycle otherLessonCycle = (LessonCycle) obj;
        return getSubject().equals(otherLessonCycle.getSubject()) &&
                id == otherLessonCycle.id;
    }

    @Override
    public String toString() {
        return "LessonCycle{" + course +
                ", capacity=" + getStudentCapacity() +
                ", vacancies=" + getVacancies() +
                '}';
    }

    public boolean hasStudent(Student student) {
        return enrolledStudents.contains(student);
    }
}
