package com.futuredyme.Dto.Generic.Secondary;

import com.futuredyme.Dto.Generic.Tertiary.CarouselOptionDto;
import com.futuredyme.Dto.Interfaces.CollectionDto;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.Carousel;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * DTO for {@link Carousel}
 */
@GenerateZodSchema
public class CarouselDto implements Serializable, CollectionDto<CarouselOptionDto, Long>, DtoWrapper<Carousel, CarouselDto, Long> {
    private final Long id;
    private final String name;
    private final Integer carouselOrdinal;
    private final Long carouselGroupId;
    private final List<CarouselOptionDto> carouselOptionDtos;

    public CarouselDto(Long id, String name, Integer carouselOrdinal, Long carouselGroupId,
                       List<CarouselOptionDto> carouselOptions) {
        this.id = id;
        this.name = name;
        this.carouselOrdinal = carouselOrdinal;
        this.carouselGroupId = carouselGroupId;
        this.carouselOptionDtos = carouselOptions;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Integer getCarouselOrdinal() {
        return carouselOrdinal;
    }

    public Long getCarouselGroupId() {
        return carouselGroupId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CarouselDto entity = (CarouselDto) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.name, entity.name) &&
                Objects.equals(this.carouselOrdinal, entity.carouselOrdinal) &&
                Objects.equals(this.carouselGroupId, entity.carouselGroupId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name,  carouselOrdinal, carouselGroupId);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "name = " + name + ", " +
                "carouselOrdinal = " + carouselOrdinal + ", " +
                "carouselGroupId = " + carouselGroupId + ")";
    }


    @Override
    public List<CarouselOptionDto> getItemDtoList() {
        return getCarouselOptionDtos();
    }

    @Override
    public Set<Long> getElementIdSet() {
        return carouselOptionDtos.stream().map(CarouselOptionDto::getWorkProjectSeriesSchemaId).collect(Collectors.toSet());
    }

    public List<CarouselOptionDto> getCarouselOptionDtos() {
        return carouselOptionDtos;
    }

    @Override
    public CarouselDto unWrapDto() {
        return this;
    }
}