package com.futuredyme.Sandbox.SchoolGenerators;

import com.futuredyme.Dto.Generic.Primary.CarouselGroupDto;
import com.futuredyme.ServiceLayers.V2.Services.Carousel.CarouselGroupService;
import com.futuredyme.ServiceLayers.V2.Services.Carousel.CarouselOrderService;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CarouselOptimizer implements Runnable {

    private final CarouselOrderService carouselOrderService;
    private final CarouselGroupService carouselGroupService;

    public CarouselOptimizer(CarouselOrderService carouselOrderService, CarouselGroupService carouselGroupService) {
        this.carouselOrderService = carouselOrderService;
        this.carouselGroupService = carouselGroupService;
    }

    @Override
    public void run() {

        List<CarouselGroupDto> dtoList = carouselGroupService.getDtoList();
        for (CarouselGroupDto carouselGroupDto : dtoList) {
            carouselOrderService.resetCarouselGroupAssignments(carouselGroupDto);
        }

    }

}
