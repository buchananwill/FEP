package com.futuredyme.Data.EducationScheduling.Carousel;

import com.futuredyme.Data.Education.Course;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** FOR: allocating electives that are mapped to a carousel in order to optimise resources needed to provide every flexibility of choice.
 * NEEDS:
 *      1. List of courses in the carousel.
 *      2. List of electives from the students.
 * PROVIDES:
 *      1. A set of proxy TaskOfferings that pool the allocation constraints of the aligned carousel elements.
 *      2. A final mapping of Workers (TimetablePeriods) back into the LessonCycles aligned in the carousel.
 * */
public class CarouselAllocator {
    private final Set<Course> electiveCourses;

    private final List<Set<Course>> studentChoices;

    private final int electivesPerStudent;

    private final ElectiveCarouselMatrix<Course> electiveCarouselMatrix;



    public CarouselAllocator(Set<Course> electiveCourses, List<Set<Course>> studentChoices, int electivesPerStudent) {
        this.electiveCourses = electiveCourses;

        Set<CarouselElement<Course>> carouselElementSet = electiveCourses.stream().map(CarouselElement::new).collect(Collectors.toSet());

        this.studentChoices = studentChoices;
        this.electivesPerStudent = electivesPerStudent;

        List<Set<CarouselElement<Course>>> listOfCarouselChoices = studentChoices.stream()
                .map(courses -> courses.stream().map(CarouselElement::new).collect(Collectors.toSet()))
                .toList();

        electiveCarouselMatrix = new ElectiveCarouselMatrix<>(
                carouselElementSet,
                electivesPerStudent,
                listOfCarouselChoices);
    }
}
