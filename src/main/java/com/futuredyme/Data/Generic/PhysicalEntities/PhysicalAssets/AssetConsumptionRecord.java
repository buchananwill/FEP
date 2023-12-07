package com.futuredyme.Data.Generic.PhysicalEntities.PhysicalAssets;

import jakarta.persistence.*;

/**
 * All fields should be considered final EXCEPT consumption.
 * */
@Entity
@Table(name = "asset_consumption_record")
public class AssetConsumptionRecord {

    @Id
    @GeneratedValue
    private Long id;

    @OneToOne
    @PrimaryKeyJoinColumn(name = "id")
    private Asset asset;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    private ConsumptionUnit consumptionUnit;

    private Double consumption;

    public AssetConsumptionRecord() {
    }

    public Double getConsumption() {
        return consumption;
    }

    public void setConsumption(Double consumption) {
        this.consumption = consumption;
    }

    public Long getId() {
        return id;
    }

    public Asset getAsset() {
        return asset;
    }

    public void setAsset(Asset asset) {
        this.asset = asset;
    }

    public ConsumptionUnit getConsumptionUnit() {
        return consumptionUnit;
    }

    public void setConsumptionUnit(ConsumptionUnit consumptionUnit) {
        this.consumptionUnit = consumptionUnit;
    }
}
