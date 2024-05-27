package com.futuredyme.ServiceLayers.V2.Controllers.Carousel;

import com.futuredyme.Dto.Generic.Tertiary.CarouselOrderItemDto;
import com.futuredyme.Entities.CarouselScheduling.CarouselOrder;
import com.futuredyme.Dto.Generic.Secondary.CarouselOrderDto;
import com.futuredyme.Entities.CarouselScheduling.CarouselOrderItem;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudControllerForCollections;
import com.futuredyme.ServiceLayers.V2.Interfaces.CollectionBatchService;
import com.futuredyme.ServiceLayers.V2.Services.Carousel.CarouselOrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping(value = CarouselGroupController.CAROUSEL_GROUPS_ENDPOINT + "/orders")
public class CarouselOrderController extends AbstractCrudControllerForCollections<CarouselOrder, CarouselOrderDto, CarouselOrderItem, WorkProjectSeriesSchema, UUID, CarouselOrderItemDto> {

    private final Logger logger = LoggerFactory.getLogger(CarouselOrderController.class);

    private final CarouselOrderService carouselOrderService;

    public CarouselOrderController(CarouselOrderService carouselOrderService) {
        this.carouselOrderService = carouselOrderService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @Override
    protected CollectionBatchService<CarouselOrder, CarouselOrderItem, WorkProjectSeriesSchema, UUID, CarouselOrderDto, CarouselOrderItemDto> getCollectionBatchService() {
        return carouselOrderService;
    }
}