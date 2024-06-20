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



    public Function<? super WorkSchemaNode, ? extends List<WorkSeriesBundleItem>> getWorkSeriesBundleItems() {
        return null;
    }


    @Override
    public WorkSeriesSchemaBundleDto convertToDto() {
        return WorkSeriesSchemaBundleDto.extract(this);
    }

    @Override
    public List<WorkSeriesBundleItem> getIntersectionItems() {
        return List.of();
    }
}