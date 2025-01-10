package com.futuredyme.Dto.Generic.Tertiary;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Dto.Interfaces.IntersectionDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkSchema;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroup;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroupOption;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;


import java.io.Serializable;
import java.util.Objects;

/**
 * DTO for {@link CarouselGroupOption}
 */

public class CarouselGroupOptionDto implements Serializable, DtoWrapper<CarouselGroupOption, CarouselGroupOptionDto, Long>, IntersectionDto<Long, Long>, LongIdentifiable {
    private final Long id;
    private final Long carouselGroupId;
    private final Long workSchemaId;

    public CarouselGroupOptionDto(Long id, Long carouselGroupId, Long workSchemaId) {
        this.id = id;
        this.carouselGroupId = carouselGroupId;
        this.workSchemaId = workSchemaId;
    }

    public static CarouselGroupOptionDto extract(CarouselGroupOption carouselGroupOption) {
        return new CarouselGroupOptionDto(
                carouselGroupOption.getId(),
                carouselGroupOption.getCarouselGroup().getId(),
                carouselGroupOption.getWorkSchema().getId()
        );
    }

    public Long getId() {
        return id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, carouselGroupId, workSchemaId);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CarouselGroupOptionDto entity = (CarouselGroupOptionDto) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.carouselGroupId, entity.carouselGroupId) &&

                Objects.equals(this.workSchemaId, entity.workSchemaId);

    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "carouselGroupId = " + carouselGroupId + ", " +

                "workSchemaId = " + workSchemaId + ")";
    }

    /**
     * {@link CarouselGroup}
     * */
    @Override
    public Long getIdEntityA() {
        return getCarouselGroupId();
    }

    public Long getCarouselGroupId() {
        return carouselGroupId;
    }

    /**
     * {@link WorkSchema}
     * */
    @Override
    public Long getIdEntityB() {
        return getWorkSchemaId();
    }

    public Long getWorkSchemaId() {
        return workSchemaId;
    }
}