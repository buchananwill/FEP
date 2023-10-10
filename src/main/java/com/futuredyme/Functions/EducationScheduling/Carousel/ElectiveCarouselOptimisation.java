package com.futuredyme.Functions.EducationScheduling.Carousel;

import com.futuredyme.Data.EducationScheduling.Course.Course;
import com.futuredyme.Data.Specific.Education.Elective;
import com.futuredyme.Data.Specific.Education.ElectiveRanking;
import jakarta.persistence.Inheritance;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class ElectiveCarouselOptimisation {
    public static LeanElectiveCarouselMatrix<Course> convertElectiveRankingsToMatrix(List<ElectiveRanking> electiveRankingList, Integer electiveCarouselLength) {
        List<List<Course>> courseElectiveList = electiveRankingList.stream()
                .map(ElectiveRanking::getElectives)
                .map(list -> list.stream().map(Elective::getCourse).toList())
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


}
