package com.futuredyme.Dto.Generic.Tertiary;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Dto.Interfaces.IntersectionDto;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroup;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroupOption;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/**
 * DTO for {@link CarouselGroupOption}
 */
@GenerateZodSchema
public class CarouselGroupOptionDto implements Serializable, DtoWrapper<CarouselGroupOption, CarouselGroupOptionDto, Long>, IntersectionDto<UUID, Long>, LongIdentifiable {
    private final Long id;
    private final UUID carouselGroupId;
    private final Long workProjectSeriesSchemaId;

    public CarouselGroupOptionDto(Long id, UUID carouselGroupId, Long workProjectSeriesSchemaId) {
        this.id = id;
        this.carouselGroupId = carouselGroupId;
        this.workProjectSeriesSchemaId = workProjectSeriesSchemaId;
    }

    public static CarouselGroupOptionDto extract(CarouselGroupOption carouselGroupOption) {
        return new CarouselGroupOptionDto(
                carouselGroupOption.getId(),
                carouselGroupOption.getCarouselGroup().getId(),
                carouselGroupOption.getWorkProjectSeriesSchema().getId()
        );
    }

    public Long getId() {
        return id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, carouselGroupId, workProjectSeriesSchemaId);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CarouselGroupOptionDto entity = (CarouselGroupOptionDto) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.carouselGroupId, entity.carouselGroupId) &&

                Objects.equals(this.workProjectSeriesSchemaId, entity.workProjectSeriesSchemaId);

    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "carouselGroupId = " + carouselGroupId + ", " +

                "workProjectSeriesSchemaId = " + workProjectSeriesSchemaId + ")";
    }

    @Override
    public CarouselGroupOptionDto unWrapDto() {
        return this;
    }

    /**
     * {@link CarouselGroup}
     * */
    @Override
    public UUID getIdEntityA() {
        return getCarouselGroupId();
    }

    public UUID getCarouselGroupId() {
        return carouselGroupId;
    }

    /**
     * {@link com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema}
     * */
    @Override
    public Long getIdEntityB() {
        return getWorkProjectSeriesSchemaId();
    }

    public Long getWorkProjectSeriesSchemaId() {
        return workProjectSeriesSchemaId;
    }
}