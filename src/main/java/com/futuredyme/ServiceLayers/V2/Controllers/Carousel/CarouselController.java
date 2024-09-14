package com.futuredyme.ServiceLayers.V2.Controllers.Carousel;

import com.futuredyme.Dto.Generic.Secondary.CarouselDto;
import com.futuredyme.Dto.Generic.Tertiary.CarouselOptionDto;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.Carousel;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOption;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudBatchController;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudControllerForCollections;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseBatchService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseService;
import com.futuredyme.ServiceLayers.V2.Interfaces.CollectionBatchService;
import com.futuredyme.ServiceLayers.V2.Services.Carousel.CarouselBatchService;
import com.futuredyme.ServiceLayers.V2.Services.Carousel.CarouselService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = CarouselGroupController.CAROUSEL_GROUPS_ENDPOINT + "/carousels")
public class CarouselController extends AbstractCrudBatchController<
        Carousel,
        CarouselDto,
        Long
        > {

    private final Logger logger = LoggerFactory.getLogger(CarouselController.class);

    private final CarouselService carouselService;
    private final CarouselBatchService carouselBatchService;

    public CarouselController(CarouselService carouselService, CarouselBatchService carouselBatchService) {
        this.carouselService = carouselService;
        this.carouselBatchService = carouselBatchService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @Override
    protected BaseBatchService<Carousel, CarouselDto, Long> getBatchingService() {
        return carouselBatchService;
    }

    @Override
    protected BaseService<Carousel, CarouselDto, Long> getBaseService() {
        return carouselService;
    }
}
