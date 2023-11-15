package com.futuredyme.Data.Generic.PhysicalEntities.PhysicalAssets;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;

import java.util.Objects;

@Entity
public class ConsumptionUnit {

    @Id
    @GeneratedValue
    private Integer unitID;

    @Column(unique = true)
    private String unitName;

    public ConsumptionUnit() {
    }

    public Integer getUnitID() {
        return unitID;
    }

    public void setUnitID(Integer unitID) {
        this.unitID = unitID;
    }

    public String getUnitName() {
        return unitName;
    }

    public void setUnitName(String unitName) {
        this.unitName = unitName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ConsumptionUnit that)) return false;
        if (unitID != null) return Objects.equals(unitID, that.getUnitID());
        else return Objects.equals(unitName, that.getUnitName());
    }

    @Override
    public int hashCode() {
        if (unitID != null)
            return Objects.hash(unitID);
        else return Objects.hash(unitName);

    }
}
