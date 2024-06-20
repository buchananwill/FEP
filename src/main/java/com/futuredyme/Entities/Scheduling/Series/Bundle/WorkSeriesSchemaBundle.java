package com.futuredyme.Entities.Scheduling.Series.Bundle;

import com.futuredyme.Entities.Interfaces.CollectionEntity;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Dto.Generic.Primary.WorkSeriesSchemaBundleDto;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeLevel;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;

@Entity
@Table(name = "work_series_schema_bundle")
public class WorkSeriesSchemaBundle implements
        CollectionEntity<WorkSeriesSchemaBundle, WorkSeriesBundleItem, WorkProjectSeriesSchema>,
        SelfSerializing<WorkSeriesSchemaBundle, WorkSeriesSchemaBundleDto, UUID> {

    public static final String CAMEL_CASE = "workSeriesSchemaBundle";

    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "name", unique = true, length = 36)
    private String name;

    @ManyToOne
    @JoinColumn(name = "knowledge_level_id")
    private KnowledgeLevel knowledgeLevel;

    @OneToMany(mappedBy = "workSeriesSchemaBundle", cascade = CascadeType.ALL, orphanRemoval = true)
    private Function<? super WorkSchemaNode, ? extends List<WorkSeriesBundleItem>> workSeriesBundleItems = new ArrayList<>();
    @OneToMany(mappedBy = "workSeriesSchemaBundle")
    private Collection<WorkSchemaNodeAssignment> workSchemaNodeAssignments = new ArrayList<>();

    /** For <strong>Hibernate</strong>. */
    protected WorkSeriesSchemaBundle() {
    }

    public WorkSeriesSchemaBundle(String name) {
        this.name = name;
        setId(UUID.randomUUID());
    }

    public KnowledgeLevel getKnowledgeLevel() {
        return knowledgeLevel;
    }

    public void setKnowledgeLevel(KnowledgeLevel knowledgeLevel) {
        this.knowledgeLevel = knowledgeLevel;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    @Override
    public Function<? super WorkSchemaNode, ? extends List<WorkSeriesBundleItem>> getIntersectionItems() {
        return getWorkSeriesBundleItems();
    }

    public Function<? super WorkSchemaNode, ? extends List<WorkSeriesBundleItem>> getWorkSeriesBundleItems() {
        return workSeriesBundleItems;
    }

    public void setWorkSeriesBundleItems(Function<? super WorkSchemaNode, ? extends List<WorkSeriesBundleItem>> workSeriesBundleItems) {
        this.workSeriesBundleItems = workSeriesBundleItems;
    }

    @Override
    public WorkSeriesSchemaBundleDto convertToDto() {
        return WorkSeriesSchemaBundleDto.extract(this);
    }

    public Collection<WorkSchemaNodeAssignment> getWorkSeriesBundleAssignments() {
        return workSchemaNodeAssignments;
    }

    public void setWorkSeriesBundleAssignments(Collection<WorkSchemaNodeAssignment> workSchemaNodeAssignments) {
        this.workSchemaNodeAssignments = workSchemaNodeAssignments;
    }
}