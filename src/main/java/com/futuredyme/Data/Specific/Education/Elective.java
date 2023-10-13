package com.futuredyme.Data.Specific.Education;

import com.futuredyme.Data.EducationScheduling.Course.Course;
import jakarta.persistence.*;

@Entity
@Table(name = "electives")
@IdClass(ElectiveKey.class)
public class Elective {
    @Id
    @ManyToOne(fetch = FetchType.EAGER, cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "elective_ranking_id")
    private ElectiveRanking electiveRanking;

    @Id
    @ManyToOne(fetch = FetchType.EAGER, cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "course_id")
    private Course course;

    private int sequencePosition;
    private boolean isActive;

    public Elective() {
    }

    public Elective(Course course) {
        setCourse(course);
        setActive(true);
    }

    public boolean isActive() {
        return isActive;
    }

    public void setActive(boolean active) {
        isActive = active;
    }

    public ElectiveRanking getElectiveRanking() {
        return electiveRanking;
    }

    public void setElectiveRanking(ElectiveRanking electiveRanking) {
        this.electiveRanking = electiveRanking;
    }

    public Course getCourse() {
        return course;
    }

    public void setCourse(Course course) {
        this.course = course;
    }

    public int getSequencePosition() {
        return sequencePosition;
    }

    public void setSequencePosition(int sequencePosition) {
        this.sequencePosition = sequencePosition;
    }
}
