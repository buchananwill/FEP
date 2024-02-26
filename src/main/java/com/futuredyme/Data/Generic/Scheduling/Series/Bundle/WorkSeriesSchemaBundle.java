package com.futuredyme.Data.Generic.Scheduling.Series.Bundle;

import jakarta.persistence.*;

import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "series_schema_bundle")
public class WorkSeriesSchemaBundle {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @OneToMany(mappedBy = "workSeriesSchemaBundle", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<WorkSeriesBundleItem> workSeriesBundleItems = new LinkedHashSet<>();

    public Set<WorkSeriesBundleItem> getWorkSeriesBundleItems() {
        return workSeriesBundleItems;
    }

    public void setWorkSeriesBundleItems(Set<WorkSeriesBundleItem> workSeriesBundleItems) {
        this.workSeriesBundleItems = workSeriesBundleItems;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}