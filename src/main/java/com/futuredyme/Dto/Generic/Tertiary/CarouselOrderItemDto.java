package com.futuredyme.Dto.Generic.Tertiary;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Dto.Interfaces.IntersectionDto;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOption;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOrderItem;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;

import javax.annotation.Nullable;

import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * DTO for {@link CarouselOrderItem}
 */

public class CarouselOrderItemDto implements Serializable, LongIdentifiable, DtoWrapper<CarouselOrderItem, CarouselOrderItemDto, Long>, IntersectionDto<UUID, Long> {
    private final Long id;
    private final UUID carouselOrderId;
    private final Long workSchemaId;
    private final Integer preferencePosition;
    private final Boolean active;
    @Nullable
    private final Long carouselOptionId;

    public CarouselOrderItemDto(Long id, UUID carouselOrderId, Long workSchemaId, Integer preferencePosition, Boolean active, @Nullable Long carouselOptionId) {
        this.id = id;
        this.carouselOrderId = carouselOrderId;
        this.workSchemaId = workSchemaId;
        this.preferencePosition = preferencePosition;
        this.active = active;
        this.carouselOptionId = carouselOptionId;
    }

    public static CarouselOrderItemDto extract(CarouselOrderItem carouselOrderItem) {
        return new CarouselOrderItemDto(
                carouselOrderItem.getId(),
                carouselOrderItem.getCarouselOrder().getId(),
                carouselOrderItem.getWorkSchema().getId(),
                carouselOrderItem.getPreferencePosition(),
                carouselOrderItem.isActive(),
                Optional.ofNullable(carouselOrderItem.getCarouselOption()).map(CarouselOption::getId).orElse(null));
    }

    public Long getId() {
        return id;
    }

    public UUID getCarouselOrderId() {
        return carouselOrderId;
    }

    public Long getWorkSchemaId() {
        return workSchemaId;
    }

    public Integer getPreferencePosition() {
        return preferencePosition;
    }

    public Boolean getActive() {
        return active;
    }

    public Long getCarouselOptionId() {
        return carouselOptionId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CarouselOrderItemDto entity = (CarouselOrderItemDto) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.carouselOrderId, entity.carouselOrderId) &&
                Objects.equals(this.workSchemaId, entity.workSchemaId) &&
                Objects.equals(this.preferencePosition, entity.preferencePosition) &&
                Objects.equals(this.active, entity.active) &&
                Objects.equals(this.carouselOptionId, entity.carouselOptionId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, carouselOrderId, workSchemaId, preferencePosition, active, carouselOptionId);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "carouselOrderId = " + carouselOrderId + ", " +
                "workSchemaId = " + workSchemaId + ", " +
                "preferencePosition = " + preferencePosition + ", " +
                "active = " + active + ", " +
                "carouselOptionId = " + carouselOptionId + ")";
    }

    /**
     * CarouselOrder
     * */
    @Override
    public UUID getIdEntityA() {
        return carouselOrderId;
    }

    /**
     * WorkSchema
     */
    @Override
    public Long getIdEntityB() {
        return workSchemaId;
    }
}