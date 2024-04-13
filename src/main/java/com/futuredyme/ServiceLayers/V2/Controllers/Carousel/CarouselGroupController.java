package com.futuredyme.ServiceLayers.V2.Controllers.Carousel;

import com.futuredyme.Dto.Generic.Primary.CarouselGroupDto;
import com.futuredyme.Dto.Generic.Tertiary.CarouselGroupOptionDto;
import com.futuredyme.Entities.CarouselScheduling.CarouselGroup;
import com.futuredyme.Entities.CarouselScheduling.CarouselGroupOption;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudControllerForCollections;
import com.futuredyme.ServiceLayers.V2.Interfaces.CollectionBatchService;
import com.futuredyme.ServiceLayers.V2.Interfaces.CollectionService;
import com.futuredyme.ServiceLayers.V2.Services.Carousel.CarouselGroupService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping(CarouselGroupController.CAROUSEL_GROUPS_ENDPOINT)
public class CarouselGroupController extends AbstractCrudControllerForCollections<
        CarouselGroup,
        CarouselGroupDto,
        UUID,
        CarouselGroupOption,
        WorkProjectSeriesSchema,
        UUID,
        CarouselGroupOptionDto
        > {

    private static final Logger logger = LoggerFactory.getLogger(CarouselGroupController.class);
    public static final String CAROUSEL_GROUPS_ENDPOINT = ApiV2.API_V_2 + "/carouselGroups";

    private final CarouselGroupService carouselGroupService;

    public CarouselGroupController(CarouselGroupService carouselGroupService) {
        this.carouselGroupService = carouselGroupService;
    }

    @Override
    protected CollectionService<CarouselGroup, UUID, CarouselGroupOption, WorkProjectSeriesSchema, UUID, CarouselGroupDto, CarouselGroupOptionDto> getBaseService() {
        return carouselGroupService;
    }

    @Override
    protected CollectionBatchService<CarouselGroup, UUID, CarouselGroupOption, WorkProjectSeriesSchema, UUID, CarouselGroupDto, CarouselGroupOptionDto> getCollectionBatchService() {
        return carouselGroupService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }
}
