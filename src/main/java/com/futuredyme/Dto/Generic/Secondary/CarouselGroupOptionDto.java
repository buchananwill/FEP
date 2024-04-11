package com.futuredyme.Dto.Generic.Secondary;

import com.futuredyme.Dto.Interfaces.IntersectionDto;
import com.futuredyme.Entities.CarouselScheduling.CarouselGroupOption;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/**
 * DTO for {@link CarouselGroupOption}
 */
@GenerateZodSchema
public class CarouselGroupOptionDto implements Serializable, DtoWrapper<CarouselGroupOption, CarouselGroupOptionDto, Long>, IntersectionDto<UUID, UUID> {
    private final Long id;
    private final UUID carouselGroupId;
    private final String carouselGroupName;
    private final UUID workProjectSeriesSchemaId;
    private final String workProjectSeriesSchemaName;

    public CarouselGroupOptionDto(Long id, UUID carouselGroupId, String carouselGroupName, UUID workProjectSeriesSchemaId, String workProjectSeriesSchemaName) {
        this.id = id;
        this.carouselGroupId = carouselGroupId;
        this.carouselGroupName = carouselGroupName;
        this.workProjectSeriesSchemaId = workProjectSeriesSchemaId;
        this.workProjectSeriesSchemaName = workProjectSeriesSchemaName;
    }

    public static CarouselGroupOptionDto extract(CarouselGroupOption carouselGroupOption) {
        return new CarouselGroupOptionDto(
                carouselGroupOption.getId(),
                carouselGroupOption.getCarouselGroup().getId(),
                carouselGroupOption.getCarouselGroup().getName(),
                carouselGroupOption.getWorkProjectSeriesSchema().getId(),
                carouselGroupOption.getWorkProjectSeriesSchema().getName()
        );
    }

    public Long getId() {
        return id;
    }

    public UUID getCarouselGroupId() {
        return carouselGroupId;
    }

    public String getCarouselGroupName() {
        return carouselGroupName;
    }

    public UUID getWorkProjectSeriesSchemaId() {
        return workProjectSeriesSchemaId;
    }

    public String getWorkProjectSeriesSchemaName() {
        return workProjectSeriesSchemaName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CarouselGroupOptionDto entity = (CarouselGroupOptionDto) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.carouselGroupId, entity.carouselGroupId) &&
                Objects.equals(this.carouselGroupName, entity.carouselGroupName) &&
                Objects.equals(this.workProjectSeriesSchemaId, entity.workProjectSeriesSchemaId) &&
                Objects.equals(this.workProjectSeriesSchemaName, entity.workProjectSeriesSchemaName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, carouselGroupId, carouselGroupName, workProjectSeriesSchemaId, workProjectSeriesSchemaName);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "carouselGroupId = " + carouselGroupId + ", " +
                "carouselGroupName = " + carouselGroupName + ", " +
                "workProjectSeriesSchemaId = " + workProjectSeriesSchemaId + ", " +
                "workProjectSeriesSchemaName = " + workProjectSeriesSchemaName + ")";
    }

    @Override
    public CarouselGroupOptionDto unWrapDto() {
        return this;
    }

    /**
     * {@link com.futuredyme.Entities.CarouselScheduling.CarouselGroup}
     * */
    @Override
    public UUID getIdEntityA() {
        return getCarouselGroupId();
    }

    /**
     * {@link com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema}
     * */
    @Override
    public UUID getIdEntityB() {
        return getWorkProjectSeriesSchemaId();
    }
}