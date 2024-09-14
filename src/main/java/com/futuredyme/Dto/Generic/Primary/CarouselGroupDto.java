package com.futuredyme.Dto.Generic.Primary;

import com.futuredyme.Dto.Generic.Secondary.CarouselLeanDto;
import com.futuredyme.Dto.Generic.Secondary.KnowledgeLevelDto;
import com.futuredyme.Dto.Generic.Tertiary.CarouselGroupOptionDto;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroup;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroupOption;
import com.futuredyme.Dto.Interfaces.CollectionDto;
import com.futuredyme.Entities.Interfaces.HasName;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * DTO for {@link CarouselGroup}
 */
@GenerateZodSchema
public class CarouselGroupDto implements Serializable, DtoWrapper<CarouselGroup, CarouselGroupDto, Long>, CollectionDto<CarouselGroupOptionDto, Long>, HasName {
    private final Long id;
    private final String name;
    private final List<CarouselLeanDto> carousels;
    private final List<CarouselGroupOptionDto> carouselGroupOptions;
    private final KnowledgeLevelDto knowledgeLevel;

    public CarouselGroupDto(Long id, String name, List<CarouselLeanDto> carousels, List<CarouselGroupOptionDto> carouselGroupOptions,
                            KnowledgeLevelDto knowledgeLevel) {
        this.id = id;
        this.name = name;
        this.carousels = carousels;
        this.carouselGroupOptions = carouselGroupOptions;
        this.knowledgeLevel = knowledgeLevel;
    }

    static public CarouselGroupDto extract(CarouselGroup carouselGroup) {
        List<CarouselLeanDto> leanDtoList = carouselGroup.getCarousels().stream().map(CarouselLeanDto::extract).toList();
        List<CarouselGroupOptionDto> list = carouselGroup.getCarouselGroupOptions().stream().map(CarouselGroupOption::convertToDto).toList();
        return new CarouselGroupDto(
                carouselGroup.getId(),
                carouselGroup.getName(),
                leanDtoList,
                list,
                carouselGroup.getKnowledgeLevel().convertToDto()
        );
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<CarouselLeanDto> getCarousels() {
        return carousels;
    }

    public List<CarouselGroupOptionDto> getCarouselGroupOptions() {
        return carouselGroupOptions;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CarouselGroupDto entity = (CarouselGroupDto) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.name, entity.name) &&
                Objects.equals(this.carousels, entity.carousels) &&
                Objects.equals(this.carouselGroupOptions, entity.carouselGroupOptions);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, carousels, carouselGroupOptions);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "name = " + name + ", " +
                "carousels = " + carousels + ", " +
                "carouselGroupOptions = " + carouselGroupOptions + ")";
    }

    @Override
    public CarouselGroupDto unWrapDto() {
        return this;
    }

    @Override
    public List<CarouselGroupOptionDto> getItemDtoList() {
        return getCarouselGroupOptions();
    }

    @Override
    public Set<Long> getElementIdSet() {
        return getCarouselGroupOptions().stream().map(CarouselGroupOptionDto::getWorkProjectSeriesSchemaId).collect(Collectors.toSet());
    }

    public KnowledgeLevelDto getKnowledgeLevel() {
        return knowledgeLevel;
    }
}