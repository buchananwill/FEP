package com.futuredyme.ServiceLayers.V2.Controllers.Carousel;

import com.futuredyme.Dto.Generic.Primary.CarouselGroupDto;
import com.futuredyme.Dto.Generic.Tertiary.CarouselGroupOptionDto;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroup;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroupOption;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudBatchController;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudControllerForCollections;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseBatchService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseService;
import com.futuredyme.ServiceLayers.V2.Interfaces.CollectionBatchService;
import com.futuredyme.ServiceLayers.V2.Interfaces.CollectionService;
import com.futuredyme.ServiceLayers.V2.Services.Carousel.CarouselGroupBatchService;
import com.futuredyme.ServiceLayers.V2.Services.Carousel.CarouselGroupService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(CarouselGroupController.CAROUSEL_GROUPS_ENDPOINT)
public class CarouselGroupController extends AbstractCrudBatchController<
        CarouselGroup,
        CarouselGroupDto,
        Long
        > {

    private static final Logger logger = LoggerFactory.getLogger(CarouselGroupController.class);
    public static final String CAROUSEL_GROUPS_ENDPOINT = ApiV2.API_V_2 + "/carouselGroups";

    private final CarouselGroupService carouselGroupService;
    private final CarouselGroupBatchService carouselGroupBatchService;

    public CarouselGroupController(CarouselGroupService carouselGroupService, CarouselGroupBatchService carouselGroupBatchService) {
        this.carouselGroupService = carouselGroupService;
        this.carouselGroupBatchService = carouselGroupBatchService;
    }

    @Override
    protected BaseBatchService<CarouselGroup, CarouselGroupDto, Long> getBatchingService() {
        return carouselGroupBatchService;
    }

    @Override
    protected BaseService<CarouselGroup, CarouselGroupDto, Long> getBaseService() {
        return carouselGroupService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }
}
