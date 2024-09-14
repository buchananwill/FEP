package com.futuredyme.Dto.Generic.Secondary;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.futuredyme.Dto.Generic.Primary.CarouselGroupDto;
import com.futuredyme.Dto.Generic.Tertiary.CarouselOrderItemDto;
import com.futuredyme.Dto.Interfaces.CollectionDto;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOrder;
import org.javatozod.GenerateZodSchema;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.Serializable;
import java.util.*;

/**
 * DTO for {@link CarouselOrder}
 */
@GenerateZodSchema
public class CarouselOrderDto implements Serializable, DtoWrapper<CarouselOrder, CarouselOrderDto, UUID>, CollectionDto<CarouselOrderItemDto, Long> {
    @Nullable
    private final UUID id;
    @NotNull
    private final Map<Long, CarouselOrderItemDto> carouselOrderItems;
    @Nullable
    private final Long userRoleId;
    @Nullable
    private final Long carouselGroupId;

    public CarouselOrderDto(@Nullable UUID id, @Nullable Map<Long, CarouselOrderItemDto> carouselOrderItems, @Nullable Long userRoleId,
                            @Nullable Long carouselGroupId) {
        this.id = id;
        this.carouselOrderItems = Optional.ofNullable(carouselOrderItems).orElse(new HashMap<>());
        this.userRoleId = userRoleId;
        this.carouselGroupId = carouselGroupId;
    }

    public static CarouselOrderDto exampleWithCarouselGroupDto(CarouselGroupDto carouselGroupDto) {
        return new CarouselOrderDto(
                null,
                null,
                null,
                carouselGroupDto.getId()
        );
    }

    public @Nullable UUID getId() {
        return id;
    }

    public @NotNull Map<Long, CarouselOrderItemDto> getCarouselOrderItems() {
        return carouselOrderItems;
    }

    public @Nullable Long getUserRoleId() {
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
    @JsonIgnore
    public List<CarouselOrderItemDto> getItemDtoList() {
        return carouselOrderItems.values().stream().toList();
    }

    @Override
    @JsonIgnore
    public Set<Long> getElementIdSet() {
        return carouselOrderItems.keySet();
    }

    public @Nullable Long getCarouselGroupId() {
        return carouselGroupId;
    }
}