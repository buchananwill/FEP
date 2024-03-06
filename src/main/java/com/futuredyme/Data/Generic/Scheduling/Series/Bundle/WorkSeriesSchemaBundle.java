package com.futuredyme.Data.Generic.Scheduling.Series.Bundle;

import com.futuredyme.Data.Generic.Interfaces.CollectionEntity;
import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;
import com.futuredyme.Data.Generic.Interfaces.Nameable;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.ServiceLayers.Dto.Academic.WorkSeriesSchemaBundleLeanDto;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "work_series_schema_bundle")
public class WorkSeriesSchemaBundle implements CollectionEntity<WorkSeriesSchemaBundle, WorkSeriesBundleItem, WorkProjectSeriesSchema, UUID, WorkSeriesSchemaBundleLeanDto> {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "name", unique = true, length = 36)
    private String name;

    @OneToMany(mappedBy = "workSeriesSchemaBundle", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WorkSeriesBundleItem> workSeriesBundleItems = new ArrayList<>();

    protected WorkSeriesSchemaBundle() {
    }

    public WorkSeriesSchemaBundle(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<WorkSeriesBundleItem> getWorkSeriesBundleItems() {
        return workSeriesBundleItems;
    }

    public void setWorkSeriesBundleItems(List<WorkSeriesBundleItem> workSeriesBundleItems) {
        this.workSeriesBundleItems = workSeriesBundleItems;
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

    @Override
    public WorkSeriesSchemaBundleLeanDto convertToDto() {
        return WorkSeriesSchemaBundleLeanDto.extract(this);
    }
}