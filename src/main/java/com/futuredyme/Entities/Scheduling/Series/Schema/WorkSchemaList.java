package com.futuredyme.Entities.Scheduling.Series.Schema;

import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
public class WorkSchemaList {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private UUID id;

    @OneToMany(mappedBy = "workSchemaList", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("priority ASC")
    private List<WorkSchemaListItem> workSchemaListItems = new ArrayList<>();

    @OneToOne(mappedBy = "workSchemaList", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private WorkSchemaNode workSchemaNode;

    @OneToOne(orphanRemoval = true, cascade = CascadeType.ALL)
    @JoinColumn(name = "work_project_series_schema_id")
    private WorkProjectSeriesSchema workProjectSeriesSchema;

    public WorkProjectSeriesSchema getWorkProjectSeriesSchema() {
        return workProjectSeriesSchema;
    }

    public void setWorkProjectSeriesSchema(WorkProjectSeriesSchema workProjectSeriesSchema) {
        this.workProjectSeriesSchema = workProjectSeriesSchema;
    }

    /**
     * For HIBERNATE
     * */
    public WorkSchemaList() {
    }

    public WorkSchemaList(UUID id) {
        this.id = id;
    }

    public WorkSchemaNode getWorkSchemaNode() {
        return workSchemaNode;
    }

    public void setWorkSchemaNode(WorkSchemaNode workSchemaNode) {
        this.workSchemaNode = workSchemaNode;
    }

    public List<WorkSchemaListItem> getWorkSchemaListItems() {
        return workSchemaListItems;
    }

    public void setWorkSchemaListItems(List<WorkSchemaListItem> workSchemaListItems) {
        this.workSchemaListItems = workSchemaListItems;
    }

    public UUID getId() {
        return id;
    }
}
