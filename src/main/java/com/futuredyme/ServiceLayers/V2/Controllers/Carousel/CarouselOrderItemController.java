package com.futuredyme.ServiceLayers.V2.Controllers.Carousel;

import com.futuredyme.Entities.CarouselScheduling.CarouselOrder;
import com.futuredyme.Entities.CarouselScheduling.CarouselOrderItem;
import com.futuredyme.Entities.CarouselScheduling.CarouselOrderItemDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudControllerForIntersections;
import com.futuredyme.ServiceLayers.V2.Interfaces.IntersectionService;
import com.futuredyme.ServiceLayers.V2.Services.CarouselGroup.CarouselOrderItemService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/carousels/orders/items")
public class CarouselOrderItemController extends AbstractCrudControllerForIntersections<
        CarouselOrder,
        UUID,
        CarouselOrderItem,
        CarouselOrderItemDto,
        WorkProjectSeriesSchema,
        UUID> {

    private static final Logger logger = LoggerFactory.getLogger(CarouselOrderItemController.class);

    private final CarouselOrderItemService carouselOrderItemService;

    public CarouselOrderItemController(CarouselOrderItemService carouselOrderItemService) {
        this.carouselOrderItemService = carouselOrderItemService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @Override
    protected IntersectionService<CarouselOrder, UUID, CarouselOrderItem, CarouselOrderItemDto, WorkProjectSeriesSchema, UUID> getIntersectionService() {
        return carouselOrderItemService;
    }
}
