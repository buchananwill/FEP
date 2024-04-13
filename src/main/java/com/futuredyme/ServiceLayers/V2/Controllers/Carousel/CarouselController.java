package com.futuredyme.ServiceLayers.V2.Controllers.Carousel;

import com.futuredyme.Dto.Generic.Secondary.CarouselDto;
import com.futuredyme.Dto.Generic.Tertiary.CarouselOptionDto;
import com.futuredyme.Entities.CarouselScheduling.Carousel;
import com.futuredyme.Entities.CarouselScheduling.CarouselOption;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudControllerForCollections;
import com.futuredyme.ServiceLayers.V2.Interfaces.CollectionBatchService;
import com.futuredyme.ServiceLayers.V2.Services.Carousel.CarouselService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping(value = CarouselGroupController.CAROUSEL_GROUPS_ENDPOINT + "/carousels")
public class CarouselController extends AbstractCrudControllerForCollections<
        Carousel,
        CarouselDto,
        UUID,
        CarouselOption,
        WorkProjectSeriesSchema,
        UUID,
        CarouselOptionDto
        >{

    private final Logger logger = LoggerFactory.getLogger(CarouselController.class);

    private final CarouselService carouselService;

    public CarouselController(CarouselService carouselService) {
        this.carouselService = carouselService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @Override
    protected CollectionBatchService<Carousel, UUID, CarouselOption, WorkProjectSeriesSchema, UUID, CarouselDto, CarouselOptionDto> getCollectionBatchService() {
        return carouselService;
    }


}
