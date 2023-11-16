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
    private Integer id;

    @Column(unique = true)
    private String unitName;

    public ConsumptionUnit() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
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
        if (id != null) return Objects.equals(id, that.getId());
        else return Objects.equals(unitName, that.getUnitName());
    }

    @Override
    public int hashCode() {
        if (id != null)
            return Objects.hash(id);
        else return Objects.hash(unitName);

    }
}
