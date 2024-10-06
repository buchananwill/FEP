package com.futuredyme.Sandbox.JuddGenerators;

import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroup;
import com.futuredyme.Scheduling.Carousel.Optimisation.ElectiveCarouselOptimisation;
import com.futuredyme.ServiceLayers.Repositories.CarouselGroupRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class JuddCarouselOptimizer implements Runnable {

    private final CarouselGroupRepository carouselGroupRepository;
    private final ElectiveCarouselOptimisation electiveCarouselOptimisation;

    public JuddCarouselOptimizer(CarouselGroupRepository carouselGroupRepository, ElectiveCarouselOptimisation electiveCarouselOptimisation) {
        this.carouselGroupRepository = carouselGroupRepository;
        this.electiveCarouselOptimisation = electiveCarouselOptimisation;
    }

    @Override
    @Transactional
    public void run() {

        List<CarouselGroup> carouselGroups = carouselGroupRepository.findAll();
        carouselGroups.forEach(this::optimizeGroup);

    }

    private void optimizeGroup(CarouselGroup carouselGroup) {
        electiveCarouselOptimisation.initialiseAndPersistCarouselOptions(carouselGroup);
    }
}
