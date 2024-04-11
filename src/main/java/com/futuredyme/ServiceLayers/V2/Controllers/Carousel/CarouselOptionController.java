package com.futuredyme.ServiceLayers.V2.Controllers.Carousel;

import com.futuredyme.Entities.CarouselScheduling.Carousel;
import com.futuredyme.Entities.CarouselScheduling.CarouselOption;
import com.futuredyme.Dto.Generic.Secondary.CarouselOptionDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudControllerForBiIntersections;
import com.futuredyme.ServiceLayers.V2.Interfaces.BiIntersectionService;
import com.futuredyme.ServiceLayers.V2.Services.Carousels.CarouselOptionServiceBiBi;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping(CarouselGroupController.CAROUSEL_GROUPS_ENDPOINT + "/carousels/options")
public class CarouselOptionController extends AbstractCrudControllerForBiIntersections<
        CarouselOption, CarouselOptionDto, Carousel,
        UUID,
        WorkProjectSeriesSchema,
        UUID
        > {
    private final Logger logger = LoggerFactory.getLogger(CarouselOptionController.class);
    private final CarouselOptionServiceBiBi carouselOptionService;

    public CarouselOptionController(CarouselOptionServiceBiBi carouselOptionService) {
        this.carouselOptionService = carouselOptionService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @Override
    protected BiIntersectionService<CarouselOption, CarouselOptionDto, Carousel, UUID, WorkProjectSeriesSchema, UUID> getIntersectionService() {
        return carouselOptionService;
    }
}
