package com.futuredyme.Dto.Generic.Secondary;

import com.futuredyme.Dto.Interfaces.CollectionDto;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.CarouselScheduling.Carousel;
import com.futuredyme.Entities.CarouselScheduling.CarouselOptionDto;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * DTO for {@link Carousel}
 */
@GenerateZodSchema
public class CarouselDto implements Serializable, CollectionDto<UUID>, DtoWrapper<Carousel, CarouselDto, UUID> {
    private final UUID id;
    private final String name;
    private final UUID workProjectSeriesSchemaId;
    private final String workProjectSeriesSchemaName;
    private final Integer carouselOrdinal;
    private final UUID carouselGroupId;
    private final List<CarouselOptionDto> carouselOptions;

    public CarouselDto(UUID id, String name, UUID workProjectSeriesSchemaId, String workProjectSeriesSchemaName, Integer carouselOrdinal, UUID carouselGroupId,
                       List<CarouselOptionDto> carouselOptions) {
        this.id = id;
        this.name = name;
        this.workProjectSeriesSchemaId = workProjectSeriesSchemaId;
        this.workProjectSeriesSchemaName = workProjectSeriesSchemaName;
        this.carouselOrdinal = carouselOrdinal;
        this.carouselGroupId = carouselGroupId;
        this.carouselOptions = carouselOptions;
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
                Objects.equals(this.carouselOrdinal, entity.carouselOrdinal) &&
                Objects.equals(this.carouselGroupId, entity.carouselGroupId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, workProjectSeriesSchemaId, workProjectSeriesSchemaName, carouselOrdinal, carouselGroupId);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "name = " + name + ", " +
                "workProjectSeriesSchemaId = " + workProjectSeriesSchemaId + ", " +
                "workProjectSeriesSchemaName = " + workProjectSeriesSchemaName + ", " +
                "carouselOrdinal = " + carouselOrdinal + ", " +
                "carouselGroupId = " + carouselGroupId + ")";
    }

    @Override
    public List<UUID> getElementIdList() {
        return carouselOptions.stream().map(CarouselOptionDto::getWorkProjectSeriesSchemaId).toList();
    }

    public List<CarouselOptionDto> getCarouselOptions() {
        return carouselOptions;
    }

    @Override
    public CarouselDto unWrapDto() {
        return this;
    }
}