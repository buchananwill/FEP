package com.futuredyme.Entities.CarouselScheduling;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Dto.Interfaces.IntersectionDto;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * DTO for {@link CarouselOrderItem}
 */
@GenerateZodSchema
public class CarouselOrderItemDto implements Serializable, LongIdentifiable, DtoWrapper<CarouselOrderItem, CarouselOrderItemDto, Long>, IntersectionDto<UUID, UUID> {
    private final Long id;
    private final UUID carouselOrderId;
    private final UUID workProjectSeriesSchemaId;
    private final int preferencePosition;
    private final Boolean active;
    private final Long assignedCarouselOptionId;

    public CarouselOrderItemDto(Long id, UUID carouselOrderId, UUID workProjectSeriesSchemaId, int preferencePosition, Boolean active, Long assignedCarouselOptionId) {
        this.id = id;
        this.carouselOrderId = carouselOrderId;
        this.workProjectSeriesSchemaId = workProjectSeriesSchemaId;
        this.preferencePosition = preferencePosition;
        this.active = active;
        this.assignedCarouselOptionId = assignedCarouselOptionId;
    }

    public static CarouselOrderItemDto extract(CarouselOrderItem carouselOrderItem) {
        return new CarouselOrderItemDto(
                carouselOrderItem.getId(),
                carouselOrderItem.getCarouselOrder().getId(),
                carouselOrderItem.getWorkProjectSeriesSchema().getId(),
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

    public UUID getWorkProjectSeriesSchemaId() {
        return workProjectSeriesSchemaId;
    }

    public int getPreferencePosition() {
        return preferencePosition;
    }

    public Boolean getActive() {
        return active;
    }

    public Long getAssignedCarouselOptionId() {
        return assignedCarouselOptionId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CarouselOrderItemDto entity = (CarouselOrderItemDto) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.carouselOrderId, entity.carouselOrderId) &&
                Objects.equals(this.workProjectSeriesSchemaId, entity.workProjectSeriesSchemaId) &&
                Objects.equals(this.preferencePosition, entity.preferencePosition) &&
                Objects.equals(this.active, entity.active) &&
                Objects.equals(this.assignedCarouselOptionId, entity.assignedCarouselOptionId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, carouselOrderId, workProjectSeriesSchemaId, preferencePosition, active, assignedCarouselOptionId);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "carouselOrderId = " + carouselOrderId + ", " +
                "workProjectSeriesSchemaId = " + workProjectSeriesSchemaId + ", " +
                "preferencePosition = " + preferencePosition + ", " +
                "active = " + active + ", " +
                "assignedCarouselOptionId = " + assignedCarouselOptionId + ")";
    }

    @Override
    public CarouselOrderItemDto unWrapDto() {
        return this;
    }

    /**
     * CarouselOrder
     * */
    @Override
    public UUID getIdEntityA() {
        return carouselOrderId;
    }

    /**
     * WorkProjectSeriesSchema
     */
    @Override
    public UUID getIdEntityB() {
        return workProjectSeriesSchemaId;
    }
}