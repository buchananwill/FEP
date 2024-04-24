package com.futuredyme.Entities.Scheduling.Series.Bundle;

import com.futuredyme.Entities.Interfaces.CollectionEntity;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Dto.Generic.Primary.WorkSeriesSchemaBundleDto;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeLevel;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Entity
@Table(name = "work_series_schema_bundle")
public class WorkSeriesSchemaBundle implements
        CollectionEntity<WorkSeriesSchemaBundle, Long, WorkSeriesBundleItem, WorkProjectSeriesSchema>,
        SelfSerializing<WorkSeriesSchemaBundle, WorkSeriesSchemaBundleDto, Long> {

    public static final String CAMEL_CASE = "workSeriesSchemaBundle";

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "name", unique = true, length = 36)
    private String name;

    @ManyToOne
    @JoinColumn(name = "knowledge_level_id")
    private KnowledgeLevel knowledgeLevel;

    @OneToMany(mappedBy = "workSeriesSchemaBundle", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WorkSeriesBundleItem> workSeriesBundleItems = new ArrayList<>();
    @OneToMany(mappedBy = "workSeriesSchemaBundle")
    private Collection<WorkSeriesBundleAssignment> workSeriesBundleAssignments = new ArrayList<>();

    protected WorkSeriesSchemaBundle() {
    }

    public WorkSeriesSchemaBundle(String name) {
        this.name = name;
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

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public List<WorkSeriesBundleItem> getIntersectionItems() {
        return getWorkSeriesBundleItems();
    }

    public List<WorkSeriesBundleItem> getWorkSeriesBundleItems() {
        return workSeriesBundleItems;
    }

    public void setWorkSeriesBundleItems(List<WorkSeriesBundleItem> workSeriesBundleItems) {
        this.workSeriesBundleItems = workSeriesBundleItems;
    }

    @Override
    public WorkSeriesSchemaBundleDto convertToDto() {
        return WorkSeriesSchemaBundleDto.extract(this);
    }

    public Collection<WorkSeriesBundleAssignment> getWorkSeriesBundleAssignments() {
        return workSeriesBundleAssignments;
    }

    public void setWorkSeriesBundleAssignments(Collection<WorkSeriesBundleAssignment> workSeriesBundleAssignments) {
        this.workSeriesBundleAssignments = workSeriesBundleAssignments;
    }
}