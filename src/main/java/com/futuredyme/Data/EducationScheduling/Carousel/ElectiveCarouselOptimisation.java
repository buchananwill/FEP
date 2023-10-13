package com.futuredyme.Data.EducationScheduling.Carousel;

import com.futuredyme.Data.EducationScheduling.Course.Course;
import com.futuredyme.Data.Generic.Party.Type.Person;
import com.futuredyme.Data.Specific.Education.Elective;
import com.futuredyme.Data.Specific.Education.ElectiveRanking;

import java.util.*;
import java.util.stream.Collectors;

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
        return
                electiveRanking.getElectives().stream()
                .filter(Elective::isActive)
                        .map(Elective::getCourse).toList();

    }

    public static Map<CarouselElement<Course>, Set<Person>> mapCarouselElementsToPersons(LeanElectiveCarouselMatrix<Course> matrix, List<ElectiveRanking> electiveRankingList) {
        Map<Set<CarouselElement<Course>>, List<CarouselElement<Course>>> carouselSequenceMap = matrix.getCarouselSequenceMap();
        Map<CarouselElement<Course>, Set<Person>> subscriberMap = new HashMap<>();
        electiveRankingList.forEach(electiveRanking -> {
            Set<Course> courseSet = new HashSet<>(convertElectiveRankingToCourseList(electiveRanking));
            Person consumer = electiveRanking.getConsumer();
            carouselSequenceMap.get(courseSet)
                    .forEach(courseCarouselElement ->
                            subscriberMap.computeIfAbsent(courseCarouselElement, k -> new HashSet<>())
                            .add(consumer)
                    );
        });
        return subscriberMap;
    }




}
