package com.futuredyme.Data.EducationScheduling.Carousel;

import com.futuredyme.Data.EducationScheduling.Course.Course;
import com.futuredyme.Data.Party.Individual.Student;
import com.futuredyme.Sandbox.*;

import java.util.*;
import java.util.stream.Collectors;

import static com.futuredyme.Sandbox.Utils.generateStudents;

public class UnitTests {
    public static void main(String[] args) {
        RandomNameGenerator randomNameGenerator = new RandomNameGenerator();

        // Test Year Data.
        YearGroup yearGroup = YearGroup.YEAR_12;
        JuddCoursePresets juddCourses = new JuddCoursePresets();
        RandomElectiveSubjects randomElectiveSubjects = new RandomElectiveSubjects(juddCourses);
        int electivesPerStudent = 4;

        // Loop length control.
        int numberOfStudentsPerYear = 180;


        for (int i = 0; i < 1; i++) {
            List<Student> randomStudents = generateStudents(numberOfStudentsPerYear, randomNameGenerator);
            List<Set<Course>> electiveChoices = Utils.randomiseElectives(randomStudents, randomElectiveSubjects, yearGroup, electivesPerStudent);

            Map<Course, CarouselElement<Course>> courseCarouselElementMap =
                    juddCourses.getOptionalCourses(juddCourses.getAcademicLevel(yearGroup)).stream().collect(Collectors.toMap(course -> course, CarouselElement::new));

            List<Set<CarouselElement<Course>>> electivesAsCarouselElements =
                    electiveChoices.stream().map(courses -> courses.stream().map(courseCarouselElementMap::get).collect(Collectors.toSet())).toList();

            LeanElectiveCarouselMatrix<Course> courseElectiveCarouselMatrix =
                    new LeanElectiveCarouselMatrix<>(new HashSet<>(courseCarouselElementMap.values()), electivesPerStudent, electivesAsCarouselElements);

            Map<Set<CarouselElement<Course>>, List<CarouselElement<Course>>> carouselSequenceMap =
                    courseElectiveCarouselMatrix.getCarouselSequenceMap();

            // Try removing elements and see whether we can still make all the elective groups we need.

            // Try removing one element from the 2nd or 3rd columns:


            // Check all the students get their choices:
            boolean allMatch = electivesAsCarouselElements.stream().allMatch(carouselSequenceMap::containsKey);

            int[][] counts = courseElectiveCarouselMatrix.countUsageEachElement(electivesAsCarouselElements);

            for (int[] countsThisSubArray : counts) {
                StringBuilder arrayRepresentation = new StringBuilder();
                for (int element : countsThisSubArray) {
                    arrayRepresentation.append(" ").append(element);
                }
                System.out.println(arrayRepresentation);
            }
            System.out.println(allMatch);

            List<List<CarouselElement<Course>>> carouselGroupings = courseElectiveCarouselMatrix.getFullGroupingsList();

            for (List<CarouselElement<Course>> carouselGrouping : carouselGroupings) {
                Set<CarouselElement<Course>> elementsToRemove = new HashSet<>();
                int indexOf = carouselGroupings.indexOf(carouselGrouping);
                for (int elementIndex = 0; elementIndex < carouselGrouping.size(); elementIndex++) {
                    if (counts[elementIndex][indexOf]==0) elementsToRemove.add(carouselGrouping.get(elementIndex));
                }
                carouselGrouping.removeAll(elementsToRemove);
            }

            carouselGroupings.forEach(list -> {

                System.out.println("\nNext grouping: ");
                list.forEach(element -> System.out.println(element.getMappedElement().getCurriculum().academicSubject().subjectName()));
                System.out.println("Total: " + list.size() + "\n");
            });

            List<Set<CarouselElement<Course>>> carouselGroupings1 = courseElectiveCarouselMatrix.getCarouselGroupings();

            carouselGroupings1.forEach(set -> {
                System.out.println("\nNext grouping: ");
                set.forEach(element -> System.out.println(element.getMappedElement().getCurriculum().academicSubject().subjectName()));
                System.out.println("Total: " + set.size() + "\n");
            });

        }

    }
}

