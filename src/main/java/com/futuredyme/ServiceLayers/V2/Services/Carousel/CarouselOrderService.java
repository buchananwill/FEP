package com.futuredyme.ServiceLayers.V2.Services.Carousel;

import com.futuredyme.Dto.Generic.Tertiary.CarouselOrderItemDto;
import com.futuredyme.Entities.CarouselScheduling.CarouselOption;
import com.futuredyme.Entities.CarouselScheduling.CarouselOrder;
import com.futuredyme.Dto.Generic.Secondary.CarouselOrderDto;
import com.futuredyme.Entities.CarouselScheduling.CarouselOrderItem;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.ServiceLayers.Repositories.*;
import com.futuredyme.ServiceLayers.V2.Services.AbstractCollectionBatchService;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CarouselOrderService extends AbstractCollectionBatchService<CarouselOrder, CarouselOrderDto, CarouselOrderItem, WorkProjectSeriesSchema, UUID, CarouselOrderItemDto> {

    private final CarouselOrderRepository carouselOrderRepository;
    private final CarouselOrderItemRepository carouselOrderItemRepository;
    private final WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository;
    private final UserRoleRepository userRoleRepository;

    private final CarouselOptionService carouselOptionService;

    public CarouselOrderService(CarouselOrderRepository carouselOrderRepository, CarouselOrderItemRepository carouselOrderItemRepository, WorkProjectSeriesSchemaRepository workProjectSeriesSchemaRepository, UserRoleRepository userRoleRepository, CarouselOptionService carouselOptionService) {
        this.carouselOrderRepository = carouselOrderRepository;
        this.carouselOrderItemRepository = carouselOrderItemRepository;
        this.workProjectSeriesSchemaRepository = workProjectSeriesSchemaRepository;
        this.userRoleRepository = userRoleRepository;
        this.carouselOptionService = carouselOptionService;
    }

    @Override
    protected JpaRepository<CarouselOrder, UUID> getRepository() {
        return carouselOrderRepository;
    }

    @Override
    protected Specification<CarouselOrder> createSpecFromDto(CarouselOrderDto carouselOrderDto) {
        UUID carouselGroupId = carouselOrderDto.getCarouselGroupId();
        Long userRoleId = carouselOrderDto.getUserRoleId();
        Specification<CarouselOrder> carouselGroupSpec = SpecificationUtils.createSpecification(root -> root.get("carouselGroup").get("id"), carouselGroupId);
        Specification<CarouselOrder> userRoleSpec = SpecificationUtils.createSpecification(root -> root.get("userRole").get("id"), userRoleId);
        return carouselGroupSpec.and(userRoleSpec);
    }

    @Override
    protected JpaSpecificationExecutor<CarouselOrder> getSpecificationExecutor() {
        return carouselOrderRepository;
    }

    @Override
    protected Function<CarouselOrderDto, CarouselOrder> getEntityCreationWithoutItemsFunction() {
        return carouselOrderDto -> {
            Long userRoleId = carouselOrderDto.getUserRoleId();
            if (userRoleId == null) throw new IllegalArgumentException("Must supply userRoleId for Carousel Order");
            UserRole referenceById = userRoleRepository.getReferenceById(userRoleId);
            return new CarouselOrder(referenceById);
        };
    }

    @Override
    protected BiConsumer<CarouselOrderItem, CarouselOrderItemDto> getMetaDataPatcher() {
        return ((carouselOrderItem, carouselOrderItemDto) -> {
            Long assignedOptionIdFromDto = carouselOrderItemDto.getCarouselOptionId();
            if (assignedOptionIdFromDto == null) {
                carouselOrderItem.setCarouselOption(null);
            } else {
                CarouselOption entityById = carouselOptionService.getEntityById(assignedOptionIdFromDto);
                carouselOrderItem.setCarouselOption(entityById);
            }
            carouselOrderItem.setActive(carouselOrderItemDto.getActive());
            carouselOrderItem.setPreferencePosition(carouselOrderItemDto.getPreferencePosition());
        });
    }

    @Override
    protected JpaRepository<CarouselOrderItem, Long> getItemRepository() {
        return carouselOrderItemRepository;
    }

    @Override
    protected JpaRepository<WorkProjectSeriesSchema, UUID> getEntityReferencedRepository() {
        return workProjectSeriesSchemaRepository;
    }

    @Override
    protected JpaSpecificationExecutor<CarouselOrderItem> getItemExecutor() {
        return carouselOrderItemRepository;
    }

    @Override
    protected Specification<CarouselOrderItem> getCollectionIdItemSpecification(List<UUID> idList) {
        return SpecificationUtils.createSpecificationIn(root -> root.get("carouselOrder").get("id"), idList);
    }

    @Override
    protected BiFunction<CarouselOrder, WorkProjectSeriesSchema, CarouselOrderItem> getCollectionElementItemMapper() {
        return (CarouselOrderItem::new);
    }

    @Override
    protected PatchFromDto<CarouselOrder, CarouselOrderDto> getPutEntityItselfFunction() {
        return (carouselOrder, carouselOrderDto) -> carouselOrder;
    }

    @Override

    protected Function<Map<CarouselOrder, List<CarouselOrderItem>>, List<CarouselOrderDto>> getMapToDtoListFunction() {
        return carouselOrderListMap -> carouselOrderListMap.keySet().stream()
                .map(order -> new CarouselOrderDto(
                        order.getId(),
                        carouselOrderListMap.get(order).stream().map(CarouselOrderItem::convertToDto).toList().stream().collect(Collectors.toMap(
                                        CarouselOrderItemDto::getWorkProjectSeriesSchemaId,
                                        Function.identity()
                                )),
                        order.getUserRole().getId(),
                        order.getCarouselGroup().getId()
                )).toList();
    }
}
