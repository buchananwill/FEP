package com.futuredyme.Data.EducationScheduling.Carousel;

import com.futuredyme.Data.EducationScheduling.Course.Course;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import com.futuredyme.Sandbox.*;

import java.util.*;
import java.util.stream.Collectors;

import static com.futuredyme.Sandbox.Utils.generatePersons;

public class UnitTests {
    public static void main(String[] args) {
        RandomNameGenerator randomNameGenerator = new RandomNameGenerator();

        // Test Year Data.
        JuddYearGroup juddYearGroup = JuddYearGroup.YEAR_12;
        JuddCoursePresets juddCourses = new JuddCoursePresets();
        RandomElectiveSubjects randomElectiveSubjects = new RandomElectiveSubjects(juddCourses);
        int electivesPerPerson = 4;

        // Loop length control.
        int numberOfPersonsPerYear = 180;


        for (int i = 0; i < 1; i++) {
            List<Person> randomPersons = generatePersons(numberOfPersonsPerYear, randomNameGenerator);
            Map<Person, List<Course>> electiveChoices = Utils.randomiseElectives(randomPersons, randomElectiveSubjects, juddCourses.getAcademicLevel(juddYearGroup), electivesPerPerson, new HashMap<>());

            Map<Course, CarouselElement<Course>> courseCarouselElementMap =
                    juddCourses.getOptionalCourses(juddCourses.getAcademicLevel(juddYearGroup)).stream().collect(Collectors.toMap(course -> course, CarouselElement::new));

            List<Set<CarouselElement<Course>>> electivesAsCarouselElements =
                    electiveChoices.values().stream().map(courses -> courses.stream().map(courseCarouselElementMap::get).collect(Collectors.toSet())).toList();

            LeanElectiveCarouselMatrix<Course> courseElectiveCarouselMatrix =
                    new LeanElectiveCarouselMatrix<>(new HashSet<>(courseCarouselElementMap.values()), electivesPerPerson, electivesAsCarouselElements);

            Map<Set<CarouselElement<Course>>, List<CarouselElement<Course>>> carouselSequenceMap =
                    courseElectiveCarouselMatrix.getCarouselSequenceMap();

            // Try removing elements and see whether we can still make all the elective groups we need.

            // Try removing one element from the 2nd or 3rd columns:


            // Check all the persons get their choices:
            boolean allMatch = electivesAsCarouselElements.stream().allMatch(carouselSequenceMap::containsKey);

            int[][] counts = courseElectiveCarouselMatrix.countUsageEachElement();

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
                list.forEach(element -> System.out.println(element.getMappedElement().getCurriculum().getAcademicSubject().subjectName()));
                System.out.println("Total: " + list.size() + "\n");
            });

            List<Set<CarouselElement<Course>>> carouselGroupings1 = courseElectiveCarouselMatrix.getCarouselGroupings();

            carouselGroupings1.forEach(set -> {
                System.out.println("\nNext grouping: ");
                set.forEach(element -> System.out.println(element.getMappedElement().getCurriculum().getAcademicSubject().subjectName()));
                System.out.println("Total: " + set.size() + "\n");
            });

        }

    }
}

