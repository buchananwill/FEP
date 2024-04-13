package com.futuredyme.Dto.Generic.Secondary;

import com.futuredyme.Dto.Generic.Tertiary.CarouselOrderItemDto;
import com.futuredyme.Dto.Interfaces.CollectionDto;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.CarouselScheduling.CarouselOrder;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * DTO for {@link CarouselOrder}
 */
@GenerateZodSchema
public class CarouselOrderDto implements Serializable, DtoWrapper<CarouselOrder, CarouselOrderDto, UUID>, CollectionDto<CarouselOrderItemDto, UUID> {
    private final UUID id;
    private final List<CarouselOrderItemDto> carouselOrderItems;
    private final Long userRoleId;

    public CarouselOrderDto(UUID id, List<CarouselOrderItemDto> carouselOrderItems, Long userRoleId) {
        this.id = id;
        this.carouselOrderItems = carouselOrderItems;
        this.userRoleId = userRoleId;
    }

    public UUID getId() {
        return id;
    }

    public List<CarouselOrderItemDto> getCarouselOrderItems() {
        return carouselOrderItems;
    }

    public Long getUserRoleId() {
        return userRoleId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CarouselOrderDto entity = (CarouselOrderDto) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.carouselOrderItems, entity.carouselOrderItems) &&
                Objects.equals(this.userRoleId, entity.userRoleId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, carouselOrderItems, userRoleId);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "carouselOrderItems = " + carouselOrderItems + ", " +
                "userRoleId = " + userRoleId + ")";
    }

    @Override
    public CarouselOrderDto unWrapDto() {
        return this;
    }

    @Override
    public List<CarouselOrderItemDto> getItemDtoList() {
        return getCarouselOrderItems();
    }

    @Override
    public Set<UUID> getElementIdSet() {
        return carouselOrderItems.stream().map(CarouselOrderItemDto::getWorkProjectSeriesSchemaId).collect(Collectors.toSet());
    }
}