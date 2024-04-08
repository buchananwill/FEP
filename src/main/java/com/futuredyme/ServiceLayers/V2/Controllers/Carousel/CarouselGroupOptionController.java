package com.futuredyme.ServiceLayers.V2.Controllers.Carousel;

import com.futuredyme.Dto.Generic.Secondary.CarouselGroupOptionDto;
import com.futuredyme.Entities.CarouselScheduling.CarouselGroup;
import com.futuredyme.Entities.CarouselScheduling.CarouselGroupOption;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudControllerForIntersections;
import com.futuredyme.ServiceLayers.V2.Interfaces.IntersectionService;
import com.futuredyme.ServiceLayers.V2.Services.Carousels.CarouselGroupOptionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping(CarouselGroupController.CAROUSEL_GROUPS_ENDPOINT + "/{groupId}/options")
public class CarouselGroupOptionController extends AbstractCrudControllerForIntersections<CarouselGroup, UUID, CarouselGroupOption, CarouselGroupOptionDto, WorkProjectSeriesSchema, UUID> {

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
    protected IntersectionService<CarouselGroup, UUID, CarouselGroupOption, CarouselGroupOptionDto, WorkProjectSeriesSchema, UUID> getIntersectionService() {
        return carouselGroupOptionService;
    }
}
