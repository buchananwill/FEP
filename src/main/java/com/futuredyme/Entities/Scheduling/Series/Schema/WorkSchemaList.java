package com.futuredyme.Entities.Scheduling.Series.Schema;

import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Entity
@Audited
@Table(name = "work_schema_list")
public class WorkSchemaList {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private UUID id;

    @OneToMany(mappedBy = "workSchemaList", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("priority ASC")
    private List<WorkSchemaListItem> workSchemaListItems = new ArrayList<>();

    @OneToOne(orphanRemoval = true, cascade = CascadeType.ALL)
    @JoinColumn(name = "work_project_series_schema_id")
    private WorkProjectSeriesSchema workProjectSeriesSchema;
    @OneToMany(mappedBy = "workSchemaList")
    private Collection<WorkSchemaNode> workSchemaNode = new ArrayList<>();

    /**
     * For HIBERNATE
     * */
    public WorkSchemaList() {
    }

    public WorkSchemaList(UUID id) {
        this.id = id;
    }

    public WorkProjectSeriesSchema getWorkProjectSeriesSchema() {
        return workProjectSeriesSchema;
    }

    public void setWorkProjectSeriesSchema(WorkProjectSeriesSchema workProjectSeriesSchema) {
        this.workProjectSeriesSchema = workProjectSeriesSchema;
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

    public Collection<WorkSchemaNode> getWorkSchemaNode() {
        return workSchemaNode;
    }

    public void setWorkSchemaNode(Collection<WorkSchemaNode> workSchemaNode) {
        this.workSchemaNode = workSchemaNode;
    }
}
