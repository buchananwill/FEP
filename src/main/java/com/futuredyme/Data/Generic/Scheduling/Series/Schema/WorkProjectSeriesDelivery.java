package com.futuredyme.Data.Generic.Scheduling.Series.Schema;

import com.futuredyme.Data.Generic.Party.Party;
import jakarta.persistence.*;

@Entity
@Table(name = "work_project_series_delivery")
public class WorkProjectSeriesDelivery {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, optional = false)
    @JoinColumn(name = "party_id")
    private Party party;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "work_project_series_schema_id", nullable = false)
    private WorkProjectSeriesSchema workProjectSeriesSchema;

    public WorkProjectSeriesDelivery(Party party, WorkProjectSeriesSchema workProjectSeriesSchema) {
        this.party = party;
        this.workProjectSeriesSchema = workProjectSeriesSchema;
    }

    protected WorkProjectSeriesDelivery() {
    }

    public WorkProjectSeriesSchema getWorkProjectSeriesSchema() {
        return workProjectSeriesSchema;
    }

    public void setWorkProjectSeriesSchema(WorkProjectSeriesSchema workProjectSeriesSchema) {
        this.workProjectSeriesSchema = workProjectSeriesSchema;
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

}