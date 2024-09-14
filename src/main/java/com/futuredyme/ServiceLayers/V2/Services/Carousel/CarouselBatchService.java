package com.futuredyme.ServiceLayers.V2.Services.Carousel;

import com.futuredyme.Dto.Generic.Secondary.CarouselDto;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.Carousel;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import org.springframework.stereotype.Service;

@Service
public class CarouselBatchService extends AbstractBatchService<Carousel, CarouselDto, Long> {
    private final CarouselService carouselService;

    public CarouselBatchService(CarouselService carouselService) {
        super();
        this.carouselService = carouselService;
    }

    @Override
    protected AbstractBaseService<Carousel, CarouselDto, Long> getAbstractBaseService() {
        return carouselService;
    }
}
