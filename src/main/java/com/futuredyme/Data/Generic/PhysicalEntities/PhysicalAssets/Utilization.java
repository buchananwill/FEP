package com.futuredyme.Data.Generic.PhysicalEntities.PhysicalAssets;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.Party;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
public class Utilization {
    @Id
    @GeneratedValue
    private Long utilizationId;

    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    private UtilizationType utilizationType;

    @OneToOne
    private Party utilizingParty;

    @OneToOne
    private Asset utilizedAsset;

    private LocalDateTime fromDateTime;

    private LocalDateTime thruDateTime;

    public Long getUtilizationId() {
        return utilizationId;
    }

    public void setUtilizationId(Long utilizationId) {
        this.utilizationId = utilizationId;
    }

    public UtilizationType getUtilizationType() {
        return utilizationType;
    }

    public void setUtilizationType(UtilizationType utilizationType) {
        this.utilizationType = utilizationType;
    }

    public Party getUtilizingParty() {
        return utilizingParty;
    }

    public void setUtilizingParty(Party utilizingParty) {
        this.utilizingParty = utilizingParty;
    }

    public Asset getUtilizedAsset() {
        return utilizedAsset;
    }

    public void setUtilizedAsset(Asset utilizedAsset) {
        this.utilizedAsset = utilizedAsset;
    }

    public LocalDateTime getFromDateTime() {
        return fromDateTime;
    }

    public void setFromDateTime(LocalDateTime fromDateTime) {
        this.fromDateTime = fromDateTime;
    }

    public LocalDateTime getThruDateTime() {
        return thruDateTime;
    }

    public void setThruDateTime(LocalDateTime thruDateTime) {
        this.thruDateTime = thruDateTime;
    }

    public Utilization() {
    }

    public Utilization(UtilizationType utilizationType, Party utilizingParty, Asset utilizedAsset) {
        this.utilizationType = utilizationType;
        this.utilizingParty = utilizingParty;
        this.utilizedAsset = utilizedAsset;
    }
}
