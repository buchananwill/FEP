package com.futuredyme.Data.People;

import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.EducationScheduling.Carousel.CarouselCourseBuilder;
import com.futuredyme.Sandbox.YearGroup;

import java.util.Set;

public class Student extends Person {

    private Set<Course> electives;

    public Student(String firstName, String lastName) {
        super(firstName, lastName);
    }

    private YearGroup currentYearGroup;

    public YearGroup getCurrentYearGroup() {
        return currentYearGroup;
    }

    public Student setCurrentYearGroup(YearGroup currentYearGroup) {
        this.currentYearGroup = currentYearGroup;
        return this;
    }

    public Set<Course> getElectives() {
        return electives;
    }

    public void setElectives(Set<Course> electives) {
        this.electives = electives;
    }
}
