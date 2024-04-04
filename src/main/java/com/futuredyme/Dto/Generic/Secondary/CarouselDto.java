package com.futuredyme.Dto.Generic.Secondary;

import com.futuredyme.Entities.CarouselScheduling.Carousel;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/**
 * DTO for {@link Carousel}
 */
@GenerateZodSchema
public class CarouselDto implements Serializable {
    private final UUID id;
    private final String name;
    private final UUID workProjectSeriesSchemaId;
    private final String workProjectSeriesSchemaName;
    private final String workProjectSeriesSchemaShortCode;
    private final Integer carouselOrdinal;
    private final UUID carouselGroupId;

    public CarouselDto(UUID id, String name, UUID workProjectSeriesSchemaId, String workProjectSeriesSchemaName, String workProjectSeriesSchemaShortCode, Integer carouselOrdinal, UUID carouselGroupId) {
        this.id = id;
        this.name = name;
        this.workProjectSeriesSchemaId = workProjectSeriesSchemaId;
        this.workProjectSeriesSchemaName = workProjectSeriesSchemaName;
        this.workProjectSeriesSchemaShortCode = workProjectSeriesSchemaShortCode;
        this.carouselOrdinal = carouselOrdinal;
        this.carouselGroupId = carouselGroupId;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public UUID getWorkProjectSeriesSchemaId() {
        return workProjectSeriesSchemaId;
    }

    public String getWorkProjectSeriesSchemaName() {
        return workProjectSeriesSchemaName;
    }

    public String getWorkProjectSeriesSchemaShortCode() {
        return workProjectSeriesSchemaShortCode;
    }

    public Integer getCarouselOrdinal() {
        return carouselOrdinal;
    }

    public UUID getCarouselGroupId() {
        return carouselGroupId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CarouselDto entity = (CarouselDto) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.name, entity.name) &&
                Objects.equals(this.workProjectSeriesSchemaId, entity.workProjectSeriesSchemaId) &&
                Objects.equals(this.workProjectSeriesSchemaName, entity.workProjectSeriesSchemaName) &&
                Objects.equals(this.workProjectSeriesSchemaShortCode, entity.workProjectSeriesSchemaShortCode) &&
                Objects.equals(this.carouselOrdinal, entity.carouselOrdinal) &&
                Objects.equals(this.carouselGroupId, entity.carouselGroupId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, workProjectSeriesSchemaId, workProjectSeriesSchemaName, workProjectSeriesSchemaShortCode, carouselOrdinal, carouselGroupId);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "name = " + name + ", " +
                "workProjectSeriesSchemaId = " + workProjectSeriesSchemaId + ", " +
                "workProjectSeriesSchemaName = " + workProjectSeriesSchemaName + ", " +
                "workProjectSeriesSchemaShortCode = " + workProjectSeriesSchemaShortCode + ", " +
                "carouselOrdinal = " + carouselOrdinal + ", " +
                "carouselGroupId = " + carouselGroupId + ")";
    }
}