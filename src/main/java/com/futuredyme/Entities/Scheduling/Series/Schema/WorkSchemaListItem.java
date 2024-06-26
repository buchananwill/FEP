package com.futuredyme.Entities.Scheduling.Series.Schema;

import jakarta.persistence.*;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Table(name = "work_schema_list_item")
public class WorkSchemaListItem {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(cascade = CascadeType.REMOVE, optional = false)
    @JoinColumn(name = "work_project_series_schema_id", nullable = false)
    private WorkProjectSeriesSchema workProjectSeriesSchema;

    @ManyToOne(optional = false)
    @JoinColumn(name = "work_schema_list_id", nullable = false)
    private WorkSchemaList workSchemaList;

    @Column(name = "priority", nullable = false)
    private Float priority = 1F;

    @Column(name = "dominance_factor", nullable = false)
    private Float dominanceFactor = 1F;

    public Float getDominanceFactor() {
        return dominanceFactor;
    }

    public void setDominanceFactor(Float dominanceFactor) {
        this.dominanceFactor = dominanceFactor;
    }

    public Float getPriority() {
        return priority;
    }

    public void setPriority(Float priority) {
        this.priority = priority;
    }

    public WorkSchemaList getWorkSchemaList() {
        return workSchemaList;
    }

    public void setWorkSchemaList(WorkSchemaList workSchemaList) {
        this.workSchemaList = workSchemaList;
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
