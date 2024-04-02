package com.futuredyme.Data.Generic.Scheduling.Series.Bundle;

import com.futuredyme.Data.Generic.Interfaces.IntersectionEntityRead;
import com.futuredyme.Data.Generic.Party.Organization;
import jakarta.persistence.*;

@Entity
@Table(name = "work_series_bundle_assignment")
public class WorkSeriesBundleAssignment implements IntersectionEntityRead<Organization, WorkSeriesSchemaBundle> {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "party_id")
    private Organization organization;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "work_series_schema_bundle_id", nullable = false)
    private WorkSeriesSchemaBundle workSeriesSchemaBundle;

    public WorkSeriesSchemaBundle getSeriesSchemaBundle() {
        return workSeriesSchemaBundle;
    }

    public void setSeriesSchemaBundle(WorkSeriesSchemaBundle workSeriesSchemaBundle) {
        this.workSeriesSchemaBundle = workSeriesSchemaBundle;
    }

    public WorkSeriesBundleAssignment(Organization organization, WorkSeriesSchemaBundle workSeriesSchemaBundle) {
        this.organization = organization;
        this.workSeriesSchemaBundle = workSeriesSchemaBundle;
    }

    protected WorkSeriesBundleAssignment() {
    }

    public Organization getOrganization() {
        return organization;
    }

    public void setOrganization(Organization organization) {
        this.organization = organization;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public Organization getFirstType() {
        return getOrganization();
    }

    @Override
    public WorkSeriesSchemaBundle getSecondType() {
        return getSeriesSchemaBundle();
    }
}