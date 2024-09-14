package com.futuredyme.ServiceLayers.V2.Controllers.Carousel;

import com.futuredyme.Dto.Generic.Tertiary.CarouselGroupOptionDto;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroup;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroupOption;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudControllerForBiIntersections;
import com.futuredyme.ServiceLayers.V2.Interfaces.BiIntersectionService;
import com.futuredyme.ServiceLayers.V2.Services.Carousel.CarouselGroupOptionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping(CarouselGroupController.CAROUSEL_GROUPS_ENDPOINT + "/options")
public class CarouselGroupOptionController extends AbstractCrudControllerForBiIntersections<CarouselGroupOption, CarouselGroupOptionDto, CarouselGroup, Long, WorkProjectSeriesSchema, Long> {

    private static final Logger logger = LoggerFactory.getLogger(CarouselGroupOptionController.class);

    private final CarouselGroupOptionService carouselGroupOptionService;

    public CarouselGroupOptionController(CarouselGroupOptionService carouselGroupOptionService) {
        this.carouselGroupOptionService = carouselGroupOptionService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @Override
    protected BiIntersectionService<CarouselGroupOption, CarouselGroupOptionDto, CarouselGroup, Long, WorkProjectSeriesSchema, Long> getIntersectionService() {
        return carouselGroupOptionService;
    }
}
