package com.futuredyme.Data.EducationScheduling.Course;

import com.futuredyme.Data.Specific.Education.Curriculum;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.EducationScheduling.School.AllocationType;
import com.futuredyme.Data.HungarianAuction.Elements.EntryToken;
import jakarta.persistence.*;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Stream;

@Entity
public class Course {


    private String courseDescription;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.EAGER)
    private Curriculum curriculum;
    @OneToMany(mappedBy = "course", cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.EAGER)
    private List<SpanAllocation> spanAllocations;
    private int lessonBandwidth = 1;
    private AllocationType allocationType = AllocationType.INDEPENDENT;
    private float studentToTeacherRatio;
    private int maximumPersonsPerCycle;
    @Id
    private UUID courseId;

    /**
     * Constructor for use by application logic, via Builder.
     */
    public Course(Curriculum curriculum) {
        if (curriculum == null) {
            throw new IllegalArgumentException("Curriculum must be provided.");
        }
        this.curriculum = curriculum;
    }

    public Course() {
    }

    public UUID getCourseId() {
        return courseId;
    }

    public void setCourseId(UUID uuid) {
        this.courseId = uuid;
    }

    public String getCourseDescription() {
        return courseDescription;
    }

    public void setCourseDescription(String courseDescription) {
        this.courseDescription = courseDescription;
    }

    public List<SpanAllocation> getSpanAllocations() {
        return spanAllocations;
    }

    public void setSpanAllocations(List<SpanAllocation> spanAllocations) {
        this.spanAllocations = spanAllocations;
    }

    public AllocationType getAllocationType() {
        return allocationType;
    }

    public void setAllocationType(AllocationType allocationType) {
        this.allocationType = allocationType;
    }

    public Curriculum getCurriculum() {
        return curriculum;
    }

    public void setCurriculum(Curriculum curriculum) {
        this.curriculum = curriculum;
    }

    public List<EntryToken<CycleFactory>> getAllocationEntryTokens() {
        return spanAllocations.stream().flatMap(spanAllocation -> Stream.generate(() -> new EntryToken<CycleFactory>(spanAllocation.getSize())).limit(spanAllocation.getCount())).toList();
    }

    public void addSpanAllocations(List<Integer> lessonsTokens) {
        List<SpanAllocation> spanAllocationList = SpanAllocation.convertIntegerListToSpanAllocations(lessonsTokens);
        spanAllocationList.forEach(spanAllocation -> spanAllocation.setCourse(this));
        this.setSpanAllocations(spanAllocationList);
    }

    public int getSpanAllocationsPerCycle() {
        return spanAllocations.stream().map(spanAllocation -> (spanAllocation.getSize() * spanAllocation.getCount())).reduce(Integer::sum).orElse(0);
    }

    @Override
    public int hashCode() {
        return Objects.hash(courseId);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Course course)) return false;
        return Objects.equals(courseId, course.courseId);
    }

    @Override
    public String toString() {
        return "Course{" + curriculum + ", allocationTokens=" + spanAllocations + '}';
    }

    public float getStudentToTeacherRatio() {
        return studentToTeacherRatio;
    }

    public void setStudentToTeacherRatio(float personToTeacherRatio) {
        this.studentToTeacherRatio = personToTeacherRatio;
    }

    public int getMaximumPersonsPerCycle() {
        return maximumPersonsPerCycle;
    }

    public void setMaximumPersonsPerCycle(int maximumPersonsPerCycle) {
        this.maximumPersonsPerCycle = maximumPersonsPerCycle;
    }

    public int getLessonBandwidth() {
        return this.lessonBandwidth;
    }

    public void setLessonBandwidth(int lessonBandwidth) {
        this.lessonBandwidth = lessonBandwidth;
    }
}
