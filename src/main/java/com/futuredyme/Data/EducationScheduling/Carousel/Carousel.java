package com.futuredyme.Data.EducationScheduling.Carousel;

import com.futuredyme.Data.EducationScheduling.Course.Course;
import com.futuredyme.Data.Specific.Education.Elective;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Entity
public class Carousel {
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.EAGER)
    @JoinTable(
            name = "carousel_course_combinations",
            joinColumns = @JoinColumn(name = "carousel_id"),
            inverseJoinColumns = @JoinColumn(name = "course_id")
    )
    Set<Course> carouselCourses = new HashSet<>();
    @OneToMany(mappedBy = "assignedCarousel", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    Set<Elective> subscribers = new HashSet<>();
    @Id
    @GeneratedValue
    private Long carouselId;
    private Integer carouselOrdinal;

    public Carousel() {
    }

    public Set<Elective> getSubscribersPerCourse(Course course) {
        return subscribers.stream().filter(elective -> elective.getCourse().equals(course)).collect(Collectors.toSet());
    }

    public Long getCarouselId() {
        return carouselId;
    }

    public void setCarouselId(Long carouselId) {
        this.carouselId = carouselId;
    }

    public Set<Course> getCarouselCourses() {
        return carouselCourses;
    }

    public void setCarouselCourses(Set<Course> carouselCourses) {
        this.carouselCourses = carouselCourses;
    }

    public Set<Elective> getSubscribers() {
        return subscribers;
    }

    public void setSubscribers(Set<Elective> subscribers) {
        this.subscribers = subscribers;
    }

    public Integer getCarouselOrdinal() {
        return carouselOrdinal;
    }

    public void setCarouselOrdinal(Integer carouselOrdinal) {
        this.carouselOrdinal = carouselOrdinal;
    }
}
