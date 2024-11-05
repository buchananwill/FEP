package com.futuredyme.Sandbox.SchoolGenerators;

import com.futuredyme.Dto.Generic.Primary.CarouselGroupDto;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroup;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOrderItem;
import com.futuredyme.Scheduling.Carousel.Optimisation.ElectiveCarouselOptimisation;
import com.futuredyme.ServiceLayers.Repositories.CarouselGroupRepository;
import com.futuredyme.ServiceLayers.Repositories.CarouselOrderItemRepository;
import com.futuredyme.ServiceLayers.V2.Services.Carousel.CarouselOrderService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
public class CarouselOptimizer implements Runnable {

    private final CarouselGroupRepository carouselGroupRepository;
    private final ElectiveCarouselOptimisation electiveCarouselOptimisation;
    private final CarouselOrderItemRepository carouselOrderItemRepository;
    private final CarouselOrderService carouselOrderService;

    public CarouselOptimizer(CarouselGroupRepository carouselGroupRepository, ElectiveCarouselOptimisation electiveCarouselOptimisation, CarouselOrderItemRepository carouselOrderItemRepository, CarouselOrderService carouselOrderService) {
        this.carouselGroupRepository = carouselGroupRepository;
        this.electiveCarouselOptimisation = electiveCarouselOptimisation;
        this.carouselOrderItemRepository = carouselOrderItemRepository;
        this.carouselOrderService = carouselOrderService;
    }

    @Override
    public void run() {

        List<CarouselGroup> carouselGroups = carouselGroupRepository.findAll();
        List<CarouselGroupDto> list = carouselGroups.stream().map(CarouselGroup::convertToDto).toList();
        for (CarouselGroupDto carouselGroupDto : list) {
            carouselOrderService.resetCarouselGroupAssignments(carouselGroupDto);
        }

    }

    private void optimizeGroup(CarouselGroup carouselGroup) {
        List<CarouselOrderItem> activeItems = electiveCarouselOptimisation.initialiseAndPersistCarouselOptions(carouselGroup);
        electiveCarouselOptimisation.balanceCarouselOptions(activeItems);
        carouselOrderItemRepository.flush();
    }
}
