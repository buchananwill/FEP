package com.futuredyme.Entities.CarouselScheduling;

import com.futuredyme.Entities.Interfaces.ItemEntityRead;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Dto.Generic.Secondary.CarouselGroupOptionDto;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.UUID;

@Entity
@Table(name = "carousel_group_option", uniqueConstraints = {
        @UniqueConstraint(name = "uc_carousel_group_option", columnNames = {"carousel_group_id", "work_project_series_schema_id"})
})
@Audited
public class CarouselGroupOption implements ItemEntityRead<CarouselGroup, UUID, CarouselGroupOption, WorkProjectSeriesSchema>, SelfSerializing<CarouselGroupOption, CarouselGroupOptionDto, Long> {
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

    protected CarouselGroupOption() {
    }

    public CarouselGroupOption(CarouselGroup carouselGroup, WorkProjectSeriesSchema workProjectSeriesSchema) {
        this.carouselGroup = carouselGroup;
        this.workProjectSeriesSchema = workProjectSeriesSchema;
        carouselGroup.getCarouselGroupOptions().add(this);
        this.workProjectSeriesSchema.getCarouselGroupOptions().add(this);
    }

    public WorkProjectSeriesSchema getWorkProjectSeriesSchema() {
        return workProjectSeriesSchema;
    }

    public void setWorkProjectSeriesSchema(WorkProjectSeriesSchema workProjectSeriesSchema) {
        this.workProjectSeriesSchema = workProjectSeriesSchema;
    }

    public CarouselGroup getCarouselGroup() {
        return carouselGroup;
    }

    public void setCarouselGroup(CarouselGroup carouselGroup) {
        this.carouselGroup = carouselGroup;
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

    @Override
    public WorkProjectSeriesSchema getEntityB() {
        return getWorkProjectSeriesSchema();
    }

    @Override
    public CarouselGroupOptionDto convertToDto() {
        return CarouselGroupOptionDto.extract(this);
    }
}