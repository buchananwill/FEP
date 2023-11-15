package com.futuredyme.Data.Generic.PhysicalEntities.PhysicalAssets;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

import java.util.Objects;

@Entity
public class UtilizationType {

    @Id
    @GeneratedValue
    private Long utilizationTypeID;

    private String utilizationTypeName;

    public UtilizationType() {
    }

    public UtilizationType(String utilizationTypeName) {
        this.utilizationTypeName = utilizationTypeName;
    }

    public Long getUtilizationTypeID() {
        return utilizationTypeID;
    }

    public void setUtilizationTypeID(Long utilizationTypeID) {
        this.utilizationTypeID = utilizationTypeID;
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
        return Objects.equals(utilizationTypeID, that.getUtilizationTypeID());
    }

    @Override
    public int hashCode() {
        return Objects.hash(utilizationTypeID);
    }
}
