package com.futuredyme.Entities.Scheduling.Series.Bundle;

import com.futuredyme.Dto.Generic.Tertiary.WorkSeriesBundleItemDto;
import com.futuredyme.Entities.Interfaces.IntersectionEntityRead;
import com.futuredyme.Entities.Interfaces.ItemEntityRead;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "work_series_bundle_item")
public class WorkSeriesBundleItem implements ItemEntityRead<WorkSeriesSchemaBundle, Long, WorkSeriesBundleItem, WorkProjectSeriesSchema>, IntersectionEntityRead<WorkSeriesSchemaBundle, WorkProjectSeriesSchema>, SelfSerializing<WorkSeriesBundleItem, WorkSeriesBundleItemDto, Long> {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "priority_factor")
    private Double priorityFactor;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "work_project_series_schema_id", nullable = false)
    private WorkProjectSeriesSchema workProjectSeriesSchema;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "work_series_schema_bundle_id", nullable = false)
    private WorkSeriesSchemaBundle workSeriesSchemaBundle;

    public Double getPriorityFactor() {
        return priorityFactor;
    }

    public void setPriorityFactor(Double priorityFactor) {
        this.priorityFactor = priorityFactor;
    }

    public WorkSeriesBundleItem(WorkSeriesSchemaBundle workSeriesSchemaBundle, WorkProjectSeriesSchema workProjectSeriesSchema) {
        this.workProjectSeriesSchema = workProjectSeriesSchema;
        this.workSeriesSchemaBundle = workSeriesSchemaBundle;
        workSeriesSchemaBundle.getWorkSeriesBundleItems().add(this);
    }

    protected WorkSeriesBundleItem() {
    }

    @Override
    public int hashCode() {
        return Objects.hash(workProjectSeriesSchema, workSeriesSchemaBundle);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof WorkSeriesBundleItem that)) return false;
        if (id != null && that.getId() != null) return Objects.equals(id, that.getId());
        return Objects.equals(workProjectSeriesSchema, that.getWorkProjectSeriesSchema()) && Objects.equals(workSeriesSchemaBundle, that.getWorkSeriesSchemaBundle());
    }

    public Long getId() {
        return id;
    }

    public WorkProjectSeriesSchema getWorkProjectSeriesSchema() {
        return workProjectSeriesSchema;
    }

    public WorkSeriesSchemaBundle getWorkSeriesSchemaBundle() {
        return workSeriesSchemaBundle;
    }

    public void setWorkSeriesSchemaBundle(WorkSeriesSchemaBundle workSeriesSchemaBundle) {
        this.workSeriesSchemaBundle = workSeriesSchemaBundle;
    }

    public void setWorkProjectSeriesSchema(WorkProjectSeriesSchema workProjectSeriesSchema) {
        this.workProjectSeriesSchema = workProjectSeriesSchema;
    }

    public void setId(Long id) {
        this.id = id;
    }


    @Override
    public WorkSeriesSchemaBundle getEntityA() {
        return getWorkSeriesSchemaBundle();
    }

    @Override
    public WorkProjectSeriesSchema getEntityB() {
        return getWorkProjectSeriesSchema();
    }

    @Override
    public WorkSeriesBundleItemDto convertToDto() {
        return new WorkSeriesBundleItemDto(
                getId(),
                getPriorityFactor(),
                getWorkProjectSeriesSchema().getId(),
                getWorkSeriesSchemaBundle().getId()
        );
    }
}