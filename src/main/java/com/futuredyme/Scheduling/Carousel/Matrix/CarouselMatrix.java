package com.futuredyme.Scheduling.Carousel.Matrix;

import java.util.List;
import java.util.Map;
import java.util.Set;

public interface CarouselMatrix<T> {

    Map<Set<T>, List<T>> getElementSequenceMap();

    List<List<CarouselElement<T>>> getFullGroupingsList();

    int getSize();
}
