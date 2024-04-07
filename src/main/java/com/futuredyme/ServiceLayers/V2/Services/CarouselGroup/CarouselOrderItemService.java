package com.futuredyme.ServiceLayers.V2.Services.CarouselGroup;

import com.futuredyme.Entities.CarouselScheduling.CarouselOption;
import com.futuredyme.Entities.CarouselScheduling.CarouselOrder;
import com.futuredyme.Entities.CarouselScheduling.CarouselOrderItem;
import com.futuredyme.Entities.CarouselScheduling.CarouselOrderItemDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.ServiceLayers.Repositories.CarouselOrderItemRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkProjectSeriesSchemaRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractIntersectionService;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;
import java.util.function.BiFunction;
import java.util.function.Predicate;

public class CarouselOrderItemService extends AbstractIntersectionService<
        CarouselOrder,
        UUID,
        CarouselOrderItem,
        CarouselOrderItemDto,
        WorkProjectSeriesSchema,
        UUID> {

        private final CarouselOrderItemRepository carouselOrderItemRepository;

        private final CarouselOptionRepository carouselOptionRepository;

        private final WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository;

        private final CarouselOrderRepository carouselOrderRepository;

    public CarouselOrderItemService(CarouselOrderItemRepository carouselOrderItemRepository, CarouselOptionRepository carouselOptionRepository, WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository, CarouselOrderRepository carouselOrderRepository) {
        this.carouselOrderItemRepository = carouselOrderItemRepository;
        this.carouselOptionRepository = carouselOptionRepository;
        this.workProjectSeriesSchemaRepository = workProjectSeriesSchemaRepository;
        this.carouselOrderRepository = carouselOrderRepository;
    }

    @Override
    protected PatchFromDto<CarouselOrderItem, CarouselOrderItemDto> getPuttingFunction() {
        return ((carouselOrderItem, carouselOrderItemDto) -> {
            carouselOrderItem.setActive(carouselOrderItem.isActive());
            Long assignedCarouselOptionId = carouselOrderItemDto.getAssignedCarouselOptionId();
            if (assignedCarouselOptionId != null) {
                Optional<CarouselOption> byId = carouselOptionRepository.findById(assignedCarouselOptionId);
                byId.ifPresent(carouselOrderItem::setCarouselOption);
            }
            carouselOrderItem.setPreferencePosition(carouselOrderItemDto.getPreferencePosition());
            return carouselOrderItem;
        });
    }

    @Override
    protected JpaRepository<CarouselOrderItem, Long> getRepository() {
        return carouselOrderItemRepository;
    }

    @Override
    protected JpaRepository<WorkProjectSeriesSchema, UUID> getColumnEntityJpaRepository() {
        return workProjectSeriesSchemaRepository;
    }

    @Override
    protected JpaRepository<CarouselOrder, UUID> getRowEntityUJpaRepository() {
        return carouselOrderRepository;
    }

    @Override
    protected BiFunction<WorkProjectSeriesSchema, CarouselOrder, CarouselOrderItem> getIntersectionMapper() {
        return (workProjectSeriesSchema, carouselOrder) -> new CarouselOrderItem(carouselOrder, workProjectSeriesSchema);
    }

    @Override
    protected Predicate<CarouselOrderItemDto> getSaveEntityPredicate() {
        return carouselOrderItemDto -> true;
    }
}
