package com.futuredyme.Entities.Scheduling.Series.Schema;

import jakarta.persistence.*;
import jakarta.validation.Valid;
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

    /**
     * Used as a divisor for calculating effective task volume for ranking - CANNOT BE <= 0.
     * */
    public void setDominanceFactor(Float dominanceFactor) {
        if (dominanceFactor <= 0) throw new IllegalArgumentException("Dominance factor must be > 0");
        this.dominanceFactor = dominanceFactor;
    }

    /**
     * Priority is ranked in DESCENDING order (0 is lowest priority)
     * */
    public Float getPriority() {
        return priority;
    }

    /**
     * Must be >= 0
     * */
    public void setPriority(Float priority) {
        if (priority < 0) throw new IllegalArgumentException("Lowest accepted priority is 0");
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
