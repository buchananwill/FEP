package com.futuredyme.ServiceLayers.V2.Controllers.Carousel;

import com.futuredyme.Entities.CarouselScheduling.Carousel;
import com.futuredyme.Entities.CarouselScheduling.CarouselOption;
import com.futuredyme.Entities.CarouselScheduling.CarouselOptionDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudControllerForIntersections;
import com.futuredyme.ServiceLayers.V2.Interfaces.IntersectionService;
import com.futuredyme.ServiceLayers.V2.Services.Carousels.CarouselOptionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping(CarouselGroupController.CAROUSEL_GROUPS_ENDPOINT + "/carousels/options")
public class CarouselOptionController extends AbstractCrudControllerForIntersections<
        Carousel,
        UUID,
        CarouselOption,
        CarouselOptionDto,
        WorkProjectSeriesSchema,
        UUID
        > {
    private final Logger logger = LoggerFactory.getLogger(CarouselOptionController.class);
    private final CarouselOptionService carouselOptionService;

    public CarouselOptionController(CarouselOptionService carouselOptionService) {
        this.carouselOptionService = carouselOptionService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @Override
    protected IntersectionService<Carousel, UUID, CarouselOption, CarouselOptionDto, WorkProjectSeriesSchema, UUID> getIntersectionService() {
        return carouselOptionService;
    }
}
