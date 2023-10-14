package com.futuredyme.Data.EducationScheduling.Carousel;

import com.futuredyme.Data.EducationScheduling.Course.Course;
import com.futuredyme.Data.Specific.Education.Elective;
import com.futuredyme.Data.Specific.Education.ElectiveRanking;
import com.futuredyme.REST.AcademicScheduling.Services.ElectiveService;
import org.hibernate.Session;

import java.util.*;
import java.util.stream.Collectors;

import static com.futuredyme.Data.Generic.Party.TestPersistence.persistEntitySource;

public class ElectiveCarouselOptimisation {
    public static LeanElectiveCarouselMatrix<Course> convertElectiveRankingsToMatrix(List<ElectiveRanking> electiveRankingList, Integer electiveCarouselLength) {
        List<List<Course>> courseElectiveList = electiveRankingList.stream()
                .map(ElectiveCarouselOptimisation::convertElectiveRankingToCourseList)
                .toList();

        Map<Course, CarouselElement<Course>> courseCarouselElementMap = courseElectiveList.stream()
                .flatMap(List::stream)
                .distinct()
                .collect(Collectors.toMap(
                course -> course,
                CarouselElement::new
        ));

        List<Set<CarouselElement<Course>>> carouselElementSetList = courseElectiveList.stream().map(courses -> courses.stream().map(courseCarouselElementMap::get).collect(Collectors.toSet())).toList();

        return new LeanElectiveCarouselMatrix<>(new HashSet<>(courseCarouselElementMap.values()), electiveCarouselLength, carouselElementSetList);
    }

    private static List<Course> convertElectiveRankingToCourseList(ElectiveRanking electiveRanking) {
        return electiveRanking.getElectives().stream()
                .filter(Elective::isActive)
                        .map(Elective::getCourse).toList();

    }

    public static List<Carousel> assignElectivesToCarousel(LeanElectiveCarouselMatrix<Course> matrix, List<ElectiveRanking> electiveRankingList) {
        List<Carousel> carouselList = matrix.getFullGroupingsList().stream().map(list -> list.stream()
                        .map(CarouselElement::getMappedElement).toList())
                .map(list -> {
                    Carousel carousel = new Carousel();
                    carousel.getCarouselCourses().addAll(list);
                    return carousel;
                })
                .toList();
        Map<Set<Course>, List<Course>> carouselElementSequenceMap = matrix.getElementSequenceMap();

        electiveRankingList.forEach(electiveRanking -> {
            Set<Course> courseSet = new HashSet<>(convertElectiveRankingToCourseList(electiveRanking));
            List<Elective> listOfActiveElectives = electiveRanking.getListOfActiveElectives();
            Map<Course, Elective> courseElectiveMap = new HashMap<>();
            listOfActiveElectives.forEach(elective -> courseElectiveMap.put(elective.getCourse(), elective));
            List<Course> courses = carouselElementSequenceMap.get(courseSet);
            for (int i = 0; i < carouselList.size(); i++) {
                Carousel carousel = carouselList.get(i);
                carousel.setCarouselOrdinal(i);
                Elective elective = courseElectiveMap.get(courses.get(i));
                elective.setAssignedCarousel(carousel);
                carousel.getSubscribers().add(elective);
            }
        });
        return carouselList;
    }

    public static void initialiseAndPersistCarousels(Session session, Integer yearGroup) {
        List<ElectiveRanking> electiveRankings = ElectiveService.getElectiveRankings(session, yearGroup);
        int activeElectiveCount = electiveRankings.get(0).getListOfActiveElectives().size();
        LeanElectiveCarouselMatrix<Course> courseLeanElectiveCarouselMatrix = convertElectiveRankingsToMatrix(electiveRankings, activeElectiveCount);
        List<Carousel> carousels = assignElectivesToCarousel(courseLeanElectiveCarouselMatrix, electiveRankings);

        persistEntitySource(session, carousels);

    }




}
