package com.futuredyme.GenericData.PhysicalEntities.PhysicalAssets;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.Objects;

@Entity
@Table(name = "utilization_type")
public class UtilizationType {

    @Id
    @GeneratedValue
    private Long id;

    private String name;

    public UtilizationType() {
    }

    public UtilizationType(String utilizationTypeName) {
        this.name = utilizationTypeName;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UtilizationType that)) return false;
        return Objects.equals(id, that.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
