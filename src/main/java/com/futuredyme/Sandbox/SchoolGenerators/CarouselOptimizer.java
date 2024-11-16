package com.futuredyme.Sandbox.SchoolGenerators;

import com.futuredyme.Dto.Generic.Secondary.CarouselOrderDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroup;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOption;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOrder;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOrderItem;
import com.futuredyme.Scheduling.Carousel.Matrix.CarouselMatrix;
import com.futuredyme.Scheduling.Carousel.Optimisation.ElectiveCarouselOptimisation;
import com.futuredyme.ServiceLayers.Repositories.CarouselOrderRepository;
import com.futuredyme.ServiceLayers.V2.Services.Carousel.CarouselOptionService;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Component
public class CarouselOptimizer {

    private final CarouselOptionService carouselOptionService;
    private final ElectiveCarouselOptimisation electiveCarouselOptimisation;
    private final CarouselOrderRepository carouselOrderRepository;

    public CarouselOptimizer(CarouselOptionService carouselOptionService, ElectiveCarouselOptimisation electiveCarouselOptimisation, CarouselOrderRepository carouselOrderRepository) {
        this.carouselOptionService = carouselOptionService;
        this.electiveCarouselOptimisation = electiveCarouselOptimisation;
        this.carouselOrderRepository = carouselOrderRepository;
    }

    @Transactional
    public List<CarouselOrderDto> optimizeCarouselAssignments(String carouselGroupName) {

        List<CarouselOrder> carouselOrderList = carouselOrderRepository.findByCarouselGroup_Name(carouselGroupName);

        if (carouselOrderList.isEmpty()) return new ArrayList<>();
        CarouselGroup carouselGroup = carouselOrderList.get(0).getCarouselGroup();
        List<CarouselOrder> carouselOrders = this.optimize(carouselGroup, carouselOrderList);
        carouselOrderRepository.flush();
        return carouselOrders.stream()
                .map(CarouselOrder::convertToDto)
                .toList();
    }


    private List<CarouselOrder> optimize(CarouselGroup carouselGroup, List<CarouselOrder> carouselOrderList) {
        // Remove old options.
        List<CarouselOption> carouselOptions = carouselGroup.getCarouselOptions();
        carouselOptionService.deleteEntitiesInList(carouselOptions);

        // Set up new ones.
        CarouselMatrix<WorkProjectSeriesSchema> workProjectSeriesSchemaCarouselMatrix = ElectiveCarouselOptimisation.convertElectiveRankingsToMatrix(carouselOrderList, carouselGroup);
        electiveCarouselOptimisation.assignOrderItemsToCarousels(workProjectSeriesSchemaCarouselMatrix, carouselOrderList, carouselGroup.getCarousels());
        List<CarouselOrderItem> orderItemList = carouselOrderList.stream()
                .map(CarouselOrder::getOrderItems)
                .flatMap(List::stream)
                .filter(CarouselOrderItem::isActive)
                .toList();
        List<CarouselOption> carouselOptionList = carouselGroup.getCarouselOptions();
        carouselOptionService.saveAll(carouselOptionList);

        // Optimise.
        electiveCarouselOptimisation.balanceCarouselOptions(orderItemList);
        return carouselOrderList;
    }

}
