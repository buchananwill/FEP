package com.futuredyme.EntityViews.WorkSchemaNode;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Immutable;

/**
 * Mapping for DB view
 */
@Getter
@Setter
@Entity
@Immutable
@Table(name = "work_project_series_schema_summary", schema = "org_example")
public class WorkProjectSeriesSchemaSummary {
    @EmbeddedId
    private WorkProjectSeriesSchemaSummaryId id;

    @Column(name = "id")
    private Long workProjectSeriesSchemaId;


    public WorkProjectSeriesSchemaSummary() {
    }

    public WorkProjectSeriesSchemaSummary(WorkProjectSeriesSchemaSummaryId id) {
        this.id = id;
    }
}