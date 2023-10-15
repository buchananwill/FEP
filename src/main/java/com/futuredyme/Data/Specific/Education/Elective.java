package com.futuredyme.Data.Specific.Education;

import com.futuredyme.Data.EducationScheduling.Carousel.Carousel;
import com.futuredyme.Data.EducationScheduling.Course.Course;
import jakarta.persistence.*;

import java.util.List;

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

    private int preferencePosition;
    private boolean isActive;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.EAGER)
    private Carousel assignedCarousel;

    public Elective() {
    }

    public Elective(Course course) {
        setCourse(course);
        setActive(true);
    }

    public Carousel getAssignedCarousel() {
        return assignedCarousel;
    }

    public void setAssignedCarousel(Carousel assignedCarousel) {
        this.assignedCarousel = assignedCarousel;
        assignedCarousel.getSubscribers().add(this);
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

    public int getPreferencePosition() {
        return preferencePosition;
    }

    public void setPreferencePosition(int sequencePosition) {
        this.preferencePosition = sequencePosition;
    }
}
