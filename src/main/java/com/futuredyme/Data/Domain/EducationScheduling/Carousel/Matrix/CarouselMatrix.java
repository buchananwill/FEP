package com.futuredyme.Data.Domain.EducationScheduling.Carousel.Matrix;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface CarouselMatrix<T> {
    Map<Set<CarouselElement<T>>, List<CarouselElement<T>>> getCarouselSequenceMap();

    Map<Set<T>, List<T>> getElementSequenceMap();

    List<Set<CarouselElement<T>>> getCarouselGroupings();

    int[][] countUsageEachElement();

    List<List<CarouselElement<T>>> getFullGroupingsList();
}
