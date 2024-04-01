package com.futuredyme.Data.Generic.Scheduling.Series.Bundle;

import com.futuredyme.Data.Generic.Interfaces.IntersectionEntity;
import com.futuredyme.Data.Generic.Party.Party;
import jakarta.persistence.*;

@Entity
@Table(name = "work_series_bundle_delivery")
public class WorkSeriesBundleDelivery implements IntersectionEntity<Party, WorkSeriesSchemaBundle> {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "party_id")
    private Party party;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "work_series_schema_bundle_id", nullable = false)
    private WorkSeriesSchemaBundle workSeriesSchemaBundle;

    public WorkSeriesSchemaBundle getSeriesSchemaBundle() {
        return workSeriesSchemaBundle;
    }

    public void setSeriesSchemaBundle(WorkSeriesSchemaBundle workSeriesSchemaBundle) {
        this.workSeriesSchemaBundle = workSeriesSchemaBundle;
    }

    public WorkSeriesBundleDelivery(Party party, WorkSeriesSchemaBundle workSeriesSchemaBundle) {
        this.party = party;
        this.workSeriesSchemaBundle = workSeriesSchemaBundle;
    }

    protected WorkSeriesBundleDelivery() {
    }

    public Party getParty() {
        return party;
    }

    public void setParty(Party party) {
        this.party = party;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public Party getFirstType() {
        return getParty();
    }

    @Override
    public WorkSeriesSchemaBundle getSecondType() {
        return getSeriesSchemaBundle();
    }
}