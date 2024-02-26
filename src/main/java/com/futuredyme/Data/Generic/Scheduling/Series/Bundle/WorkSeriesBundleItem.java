package com.futuredyme.Data.Generic.Scheduling.Series.Bundle;

import com.futuredyme.Data.Generic.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import jakarta.persistence.*;

@Entity
@Table(name = "work_series_bundle_item", uniqueConstraints = {
        @UniqueConstraint(name = "uc_work_series_bundle_item", columnNames = {"work_project_series_schema_id", "work_series_schema_bundle_id"})
})
public class WorkSeriesBundleItem {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "work_project_series_schema_id", nullable = false)
    private WorkProjectSeriesSchema workProjectSeriesSchema;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "work_series_schema_bundle_id", nullable = false)
    private WorkSeriesSchemaBundle workSeriesSchemaBundle;

    public WorkSeriesSchemaBundle getWorkSeriesSchemaBundle() {
        return workSeriesSchemaBundle;
    }

    public void setWorkSeriesSchemaBundle(WorkSeriesSchemaBundle workSeriesSchemaBundle) {
        this.workSeriesSchemaBundle = workSeriesSchemaBundle;
    }

    public WorkProjectSeriesSchema getWorkProjectSeriesSchema() {
        return workProjectSeriesSchema;
    }

    public void setWorkProjectSeriesSchema(WorkProjectSeriesSchema workProjectSeriesSchema) {
        this.workProjectSeriesSchema = workProjectSeriesSchema;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}