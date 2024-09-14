package com.futuredyme.Dto.Generic.Secondary;

import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.Carousel;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/**
 * DTO for {@link Carousel}
 */
@GenerateZodSchema
public class CarouselLeanDto implements Serializable {
    private final Long id;
    private final Integer carouselOrdinal;

    public CarouselLeanDto(Long id, Integer carouselOrdinal) {
        this.id = id;
        this.carouselOrdinal = carouselOrdinal;
    }

    public Long getId() {
        return id;
    }

    public Integer getCarouselOrdinal() {
        return carouselOrdinal;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CarouselLeanDto entity = (CarouselLeanDto) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.carouselOrdinal, entity.carouselOrdinal);
    }

    static public CarouselLeanDto extract(Carousel carousel) {
        return new CarouselLeanDto(
                carousel.getId(),
                carousel.getCarouselOrdinal()
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, carouselOrdinal);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "carouselOrdinal = " + carouselOrdinal + ")";
    }
}