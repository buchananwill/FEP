package com.futuredyme.ServiceLayers.V2.Controllers.Carousel;

import com.futuredyme.Dto.Generic.Primary.CarouselGroupDto;
import com.futuredyme.Dto.Generic.Secondary.CarouselOrderDto;
import com.futuredyme.Dto.Generic.Tertiary.CarouselOrderItemDto;
import com.futuredyme.Dto.Generic.Utility.ChordMapWithMetaData;
import com.futuredyme.Dto.Generic.Utility.HeatMapSeries;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOrder;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOrderItem;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudControllerForCollections;
import com.futuredyme.ServiceLayers.V2.Interfaces.CollectionBatchService;
import com.futuredyme.ServiceLayers.V2.Services.Carousel.CarouselOrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(value = CarouselGroupController.CAROUSEL_GROUPS_ENDPOINT + "/orders")
public class CarouselOrderController extends AbstractCrudControllerForCollections<CarouselOrder, CarouselOrderDto, CarouselOrderItem, WorkProjectSeriesSchema, Long, CarouselOrderItemDto> {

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
    protected CollectionBatchService<CarouselOrder, CarouselOrderItem, WorkProjectSeriesSchema, Long, CarouselOrderDto, CarouselOrderItemDto> getCollectionBatchService() {
        return carouselOrderService;
    }

    @PostMapping("/coAppearanceHeatMap")
    public ResponseEntity<List<HeatMapSeries<String>>> getCoAppearanceHeatMap(@RequestBody CarouselGroupDto carouselGroupDto) {
        return processResponseWithDefaultErrorHandling(
                () -> ResponseEntity.ok(carouselOrderService.getCoAppearanceHeatMap(carouselGroupDto)),
                getLogger()
        );
    }
    @PostMapping("/coAppearanceChordMap")
    public ResponseEntity<ChordMapWithMetaData<Map<String, List<String>>>> getCoAppearanceChordMap(@RequestBody CarouselGroupDto carouselGroupDto) {
        return processResponseWithDefaultErrorHandling(
                () -> ResponseEntity.ok(carouselOrderService.getChordMap(carouselGroupDto)),
                getLogger()
        );
    }
    @PostMapping("/resetCarouselGroupAssignments")
    public ResponseEntity<List<CarouselOrderDto>> resetCarouselGroupAssignments(@RequestBody CarouselGroupDto carouselGroupDto) {
        return processResponseWithDefaultErrorHandling(
                () -> ResponseEntity.ok(carouselOrderService.resetCarouselGroupAssignments(carouselGroupDto)),
                getLogger()
        );
    }



}