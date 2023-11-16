package com.futuredyme.Data.Generic.PhysicalEntities.PhysicalAssets;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

import java.util.Objects;

@Entity
public class UtilizationType {

    @Id
    @GeneratedValue
    private Integer id;

    private String utilizationTypeName;

    public UtilizationType() {
    }

    public UtilizationType(String utilizationTypeName) {
        this.utilizationTypeName = utilizationTypeName;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getUtilizationTypeName() {
        return utilizationTypeName;
    }

    public void setUtilizationTypeName(String utilizationTypeName) {
        this.utilizationTypeName = utilizationTypeName;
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
