package com.futuredyme.Dto.Generic.Tertiary;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Dto.Interfaces.IntersectionDto;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.Carousel;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselOption;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.Objects;

/**
 * DTO for {@link CarouselOption}
 */
@GenerateZodSchema
public class CarouselOptionDto implements Serializable, IntersectionDto<Long, Long>, DtoWrapper<CarouselOption, CarouselOptionDto, Long>, LongIdentifiable {
    private final Long carouselId;
    private final Long id;
    private final Long workProjectSeriesSchemaId;

    public CarouselOptionDto(Long id, Long carouselId,
                             Long workProjectSeriesSchemaId) {
        this.carouselId = carouselId;
        this.workProjectSeriesSchemaId = workProjectSeriesSchemaId;
        this.id = id;
    }

    public Long getCarouselId() {
        return carouselId;
    }

    public Long getWorkProjectSeriesSchemaId() {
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
    public Long getIdEntityA() {
        return carouselId;
    }

    /**
     * {@link com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema}
     * */
    @Override
    public Long getIdEntityB() {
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