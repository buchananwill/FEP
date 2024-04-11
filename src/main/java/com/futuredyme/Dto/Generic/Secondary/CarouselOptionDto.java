package com.futuredyme.Dto.Generic.Secondary;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Dto.Interfaces.IntersectionDto;
import com.futuredyme.Entities.CarouselScheduling.Carousel;
import com.futuredyme.Entities.CarouselScheduling.CarouselOption;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/**
 * DTO for {@link CarouselOption}
 */
@GenerateZodSchema
public class CarouselOptionDto implements Serializable, IntersectionDto<UUID, UUID>, DtoWrapper<CarouselOption, CarouselOptionDto, Long> {
    private final UUID carouselId;
    private final Long id;
    private final UUID workProjectSeriesSchemaId;

    public CarouselOptionDto(Long id, UUID carouselId,
                             UUID workProjectSeriesSchemaId) {
        this.carouselId = carouselId;
        this.workProjectSeriesSchemaId = workProjectSeriesSchemaId;
        this.id = id;
    }

    public UUID getCarouselId() {
        return carouselId;
    }

    public UUID getWorkProjectSeriesSchemaId() {
        return workProjectSeriesSchemaId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CarouselOptionDto entity = (CarouselOptionDto) o;
        return Objects.equals(this.carouselId, entity.carouselId) &&
                Objects.equals(this.workProjectSeriesSchemaId, entity.workProjectSeriesSchemaId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(carouselId, workProjectSeriesSchemaId);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "carouselId = " + carouselId + ", " +
                "workProjectSeriesSchemaId = " + workProjectSeriesSchemaId + ")";
    }

    /**
     * {@link Carousel}
     * */
    @Override
    public UUID getIdEntityA() {
        return carouselId;
    }

    /**
     * {@link com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema}
     * */
    @Override
    public UUID getIdEntityB() {
        return workProjectSeriesSchemaId;
    }

    public Long getId() {
        return id;
    }

    @Override
    public CarouselOptionDto unWrapDto() {
        return this;
    }
}