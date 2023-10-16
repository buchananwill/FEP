package com.futuredyme.Data.Generic.PhysicalAssets;

import com.futuredyme.Data.Generic.Party.Type.Party;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubSpan;
import jakarta.persistence.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public class Asset {

    @Id
    private UUID assetId = UUID.randomUUID();

    private String name;

    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private AssetType assetType;

    @ManyToMany(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private Map<CycleSubSpan, Party> cycleSubSpanPartyAssignments = new HashMap<>();

    public Asset() {
    }

    public Asset(String name, AssetType assetType) {
        this.name = name;
        this.assetType = assetType;
    }

    public Asset(String name) {
        this.name = name;
    }

    public UUID getAssetId() {
        return assetId;
    }

    public void setAssetId(UUID assetId) {
        this.assetId = assetId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public AssetType getAssetType() {
        return assetType;
    }

    public void setAssetType(AssetType assetType) {
        this.assetType = assetType;
    }

    public Map<CycleSubSpan, Party> getCycleSubSpanPartyAssignments() {
        return cycleSubSpanPartyAssignments;
    }

    public void setCycleSubSpanPartyAssignments(Map<CycleSubSpan, Party> cycleSubSpanPartyAssignments) {
        this.cycleSubSpanPartyAssignments = cycleSubSpanPartyAssignments;
    }

    @Override
    public String toString() {
        return "Asset{" +
                assetType +
                ": '" + name + "'" +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Asset asset)) return false;
        return Objects.equals(assetId, asset.assetId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(assetId);
    }
}
