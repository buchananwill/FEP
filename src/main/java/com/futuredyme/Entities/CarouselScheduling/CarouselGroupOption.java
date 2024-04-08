package com.futuredyme.Entities.CarouselScheduling;

import com.futuredyme.Entities.Interfaces.IdSettable;
import com.futuredyme.Entities.Interfaces.ItemEntityRead;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Dto.Generic.Secondary.CarouselGroupOptionDto;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "carousel_group_option", uniqueConstraints = {
        @UniqueConstraint(name = "uc_carousel_group_option", columnNames = {"carousel_group_id", "work_project_series_schema_id"})
})
@Audited
public class CarouselGroupOption implements ItemEntityRead<CarouselGroup, UUID, CarouselGroupOption, WorkProjectSeriesSchema>, SelfSerializing<CarouselGroupOption, CarouselGroupOptionDto, Long>, IdSettable<Long> {
    public static final String ENTITY_A = CarouselGroup.CAMEL_CASE;
    public static final String ENTITY_B = WorkProjectSeriesSchema.CAMEL_CASE;
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "carousel_group_id", nullable = false)
    private CarouselGroup carouselGroup;

    @ManyToOne(optional = false)
    @JoinColumn(name = "work_project_series_schema_id", nullable = false)
    private WorkProjectSeriesSchema workProjectSeriesSchema;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CarouselGroupOption that = (CarouselGroupOption) o;
        if (id != null && that.getId() != null) return Objects.equals(id, that.getId());
        return Objects.equals(carouselGroup, that.getCarouselGroup()) && Objects.equals(workProjectSeriesSchema, that.getWorkProjectSeriesSchema());
    }

    @Override
    public int hashCode() {
        return Objects.hash(carouselGroup, workProjectSeriesSchema);
    }

    protected CarouselGroupOption() {
    }

    public CarouselGroupOption(CarouselGroup carouselGroup, WorkProjectSeriesSchema workProjectSeriesSchema) {
        this.carouselGroup = carouselGroup;
        this.workProjectSeriesSchema = workProjectSeriesSchema;
        carouselGroup.getCarouselGroupOptions().add(this);
        this.workProjectSeriesSchema.getCarouselGroupOptions().add(this);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public CarouselGroup getEntityA() {
        return getCarouselGroup();
    }

    public CarouselGroup getCarouselGroup() {
        return carouselGroup;
    }

    @Override
    public WorkProjectSeriesSchema getEntityB() {
        return getWorkProjectSeriesSchema();
    }

    public WorkProjectSeriesSchema getWorkProjectSeriesSchema() {
        return workProjectSeriesSchema;
    }

    @Override
    public CarouselGroupOptionDto convertToDto() {
        return CarouselGroupOptionDto.extract(this);
    }


}