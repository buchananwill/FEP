package com.futuredyme.ServiceLayers.V2.Services.Carousel;

import com.futuredyme.Dto.Generic.Tertiary.CarouselOrderItemDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkSchema;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOption;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOrder;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOrderItem;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.ServiceLayers.Repositories.*;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBiIntersectionService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiFunction;
import java.util.function.Predicate;

@Service
public class CarouselOrderItemService extends AbstractBiIntersectionService<
        CarouselOrderItem, CarouselOrderItemDto, CarouselOrder,
        UUID,
        WorkSchema,
        Long> {

    private final EntityManager entityManager;
    @Override
    protected EntityManager getEntityManager() {
        return entityManager;
    }
        private final CarouselOrderItemRepository carouselOrderItemRepository;

        private final CarouselOptionRepository carouselOptionRepository;

        private final WorkSchemaRepository workSchemaRepository;

        private final CarouselOrderRepository carouselOrderRepository;

    public CarouselOrderItemService(EntityManager entityManager, CarouselOrderItemRepository carouselOrderItemRepository, CarouselOptionRepository carouselOptionRepository, WorkSchemaRepository workSchemaRepository, CarouselOrderRepository carouselOrderRepository) {
        this.entityManager = entityManager;
        this.carouselOrderItemRepository = carouselOrderItemRepository;
        this.carouselOptionRepository = carouselOptionRepository;
        this.workSchemaRepository = workSchemaRepository;
        this.carouselOrderRepository = carouselOrderRepository;
    }

    @Override
    protected Specification<CarouselOrderItem> createSpecFromDto(CarouselOrderItemDto carouselOrderItemDto) {
        Specification<CarouselOrderItem> schemaIdSpec = super.getSpecificationInColumnList(Optional.ofNullable(carouselOrderItemDto.getWorkSchemaId()).map(List::of).orElse(new ArrayList<>()));
        Specification<CarouselOrderItem> orderIdSpec = super.getSpecificationInRowList(Optional.ofNullable(carouselOrderItemDto.getCarouselOrderId()).map(List::of).orElse(new ArrayList<>()));
        Specification<CarouselOrderItem> isActiveSpec = SpecificationUtils.createSpecification(root-> root.get("active"), carouselOrderItemDto.getActive());
        Specification<CarouselOrderItem> preferenceSpec = SpecificationUtils.createSpecification(root-> root.get("preferencePosition"), carouselOrderItemDto.getPreferencePosition());
        Specification<CarouselOrderItem> optionSpec = SpecificationUtils.createSpecification(root-> root.get("assignedCarouselOption").get("id"), carouselOrderItemDto.getCarouselOptionId());
        return schemaIdSpec.and(orderIdSpec).and(isActiveSpec).and(preferenceSpec).and(optionSpec);
    }

    @Override
    protected PatchFromDto<CarouselOrderItem, CarouselOrderItemDto> getPatchingFunction() {
        return ((carouselOrderItem, carouselOrderItemDto) -> {
            carouselOrderItem.setActive(carouselOrderItemDto.getActive());
            Long carouselOptionIdFromDto = carouselOrderItemDto.getCarouselOptionId();
            CarouselOption carouselOption = carouselOrderItem.getCarouselOption();
            if (carouselOptionIdFromDto == null) {
                carouselOrderItem.setCarouselOption(null);
            } else if (carouselOption == null || !carouselOption.getId().equals(carouselOptionIdFromDto)) {
                carouselOptionRepository.findById(carouselOptionIdFromDto)
                        .ifPresentOrElse(
                                carouselOrderItem::setCarouselOption,
                                () -> {
                                    throw new EntityNotFoundException("CarouselOption with ID " + carouselOptionIdFromDto + " does not exist.");
                                }
                        );
            }
            Integer preferencePosition = carouselOrderItemDto.getPreferencePosition();
            carouselOrderItem.setPreferencePosition(preferencePosition);
            return carouselOrderItem;
        });
    }

    @Override
    protected JpaRepository<CarouselOrderItem, Long> getRepository() {
        return carouselOrderItemRepository;
    }

    @Override
    protected JpaSpecificationExecutor<CarouselOrderItem> getSpecificationExecutor() {
        return carouselOrderItemRepository;
    }


    @Override
    protected JpaRepository<CarouselOrder, UUID> getRowEntityUJpaRepository() {
        return carouselOrderRepository;
    }

    @Override
    protected JpaRepository<WorkSchema, Long> getColumnEntityJpaRepository() {
        return workSchemaRepository;
    }
    @Override
    protected BiFunction<WorkSchema, CarouselOrder, CarouselOrderItem> getIntersectionMapper() {
        return (workSchema, carouselOrder) -> carouselOrder.addItem(workSchema);
    }

    @Override
    protected Predicate<CarouselOrderItemDto> getSaveTransientEntityPredicate() {
        return carouselOrderItemDto -> carouselOrderItemDto.getPreferencePosition() != null;
    }

    @Override
    public String getEntityBFieldName() {
        return CarouselOrderItem.ENTITY_B;
    }

    @Override
    public String getEntityAFieldName() {
        return CarouselOrderItem.ENTITY_A;
    }



}
