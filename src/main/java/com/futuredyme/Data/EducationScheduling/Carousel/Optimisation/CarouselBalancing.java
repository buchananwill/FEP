package com.futuredyme.Data.EducationScheduling.Carousel.Optimisation;

import com.futuredyme.Data.EducationScheduling.Carousel.Carousel;
import com.futuredyme.Data.EducationScheduling.Carousel.CarouselOption;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;

import java.util.*;

public class CarouselBalancing {

    // Find all the Carousel Options that have only a single parallel class.
    // Find all the other Options of these courses.
    // Starting with the Option that has the smallest distance to the next lowest break point, attempt to swap students via the carousel balancing algorithm

    private final Map<Carousel, Set<CarouselOption>> carouselOptionHashMap = new HashMap<>();

    private final Map<ServiceProductCycleSchema, Integer> subscriberBreakPointMap = new HashMap<>();

    public CarouselBalancing(List<CarouselOption> carouselOptionList) {
        carouselOptionList.forEach(carouselOption -> carouselOptionHashMap.computeIfAbsent(carouselOption.getCarousel(), k-> new HashSet<>()).add(carouselOption));
    }
}
