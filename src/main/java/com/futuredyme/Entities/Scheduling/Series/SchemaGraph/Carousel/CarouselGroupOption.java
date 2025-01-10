package com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel;

import com.futuredyme.Entities.Interfaces.IdSettable;
import com.futuredyme.Entities.Interfaces.ItemEntityRead;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkSchema;
import com.futuredyme.Dto.Generic.Tertiary.CarouselGroupOptionDto;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.Objects;

@Entity
@Table(name = "carousel_group_option", uniqueConstraints = {
        @UniqueConstraint(name = "uc_carousel_group_option", columnNames = {"carousel_group_id", "work_project_series_schema_id"})
})
@Audited
public class CarouselGroupOption implements ItemEntityRead<CarouselGroup, CarouselGroupOption, WorkSchema>, SelfSerializing<CarouselGroupOption, CarouselGroupOptionDto, Long>, IdSettable<Long> {
    public static final String ENTITY_A = CarouselGroup.CAMEL_CASE;
    public static final String ENTITY_B = WorkSchema.CAMEL_CASE;
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "carousel_group_id", nullable = false)
    private CarouselGroup carouselGroup;

    @ManyToOne(optional = false)
    @JoinColumn(name = "work_project_series_schema_id", nullable = false)
    private WorkSchema workSchema;

    protected CarouselGroupOption() {
    }

    public CarouselGroupOption(CarouselGroup carouselGroup, WorkSchema workSchema) {
        this.carouselGroup = carouselGroup;
        this.workSchema = workSchema;
        this.workSchema.getCarouselGroupOptions().add(this);
    }

    @Override
    public int hashCode() {
        return Objects.hash(carouselGroup, workSchema);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CarouselGroupOption that = (CarouselGroupOption) o;
        if (id != null && that.getId() != null) return Objects.equals(id, that.getId());
        return Objects.equals(carouselGroup, that.getCarouselGroup()) && Objects.equals(workSchema, that.getWorkProjectSeriesSchema());
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public CarouselGroup getCarouselGroup() {
        return carouselGroup;
    }

    public WorkSchema getWorkProjectSeriesSchema() {
        return workSchema;
    }

    @Override
    public CarouselGroup getEntityA() {
        return getCarouselGroup();
    }

    @Override
    public WorkSchema getEntityB() {
        return getWorkProjectSeriesSchema();
    }

    @Override
    public CarouselGroupOptionDto convertToDto() {
        return CarouselGroupOptionDto.extract(this);
    }


}