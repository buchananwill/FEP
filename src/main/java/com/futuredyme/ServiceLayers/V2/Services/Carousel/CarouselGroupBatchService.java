package com.futuredyme.ServiceLayers.V2.Services.Carousel;

import com.futuredyme.Dto.Generic.Primary.CarouselGroupDto;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroup;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import org.springframework.stereotype.Service;

@Service
public class CarouselGroupBatchService extends AbstractBatchService<CarouselGroup, CarouselGroupDto, Long> {
    private final CarouselGroupService carouselGroupService;

    public CarouselGroupBatchService(CarouselGroupService carouselGroupService) {
        super();
        this.carouselGroupService = carouselGroupService;
    }

    @Override
    protected AbstractBaseService<CarouselGroup, CarouselGroupDto, Long> getAbstractBaseService() {
        return carouselGroupService;
    }
}
