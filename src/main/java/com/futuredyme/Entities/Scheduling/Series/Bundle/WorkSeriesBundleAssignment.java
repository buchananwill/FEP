package com.futuredyme.Entities.Scheduling.Series.Bundle;

import com.futuredyme.Dto.Generic.Tertiary.WorkSeriesBundleAssignmentDto;
import com.futuredyme.Entities.Interfaces.IdSettable;
import com.futuredyme.Entities.Interfaces.IntersectionEntityRead;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Party.Organization.Organization;
import jakarta.persistence.*;
import org.jetbrains.annotations.Nullable;

@Entity
@Table(name = "work_series_bundle_assignment")
public class WorkSeriesBundleAssignment implements IntersectionEntityRead<Organization, WorkSeriesSchemaBundle>, SelfSerializing<WorkSeriesBundleAssignment, WorkSeriesBundleAssignmentDto, Long>, IdSettable<Long> {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "organization_id")
    private Organization organization;

    @ManyToOne
    @JoinColumn(name = "work_series_schema_bundle_id")
    private WorkSeriesSchemaBundle workSeriesSchemaBundle;

    public WorkSeriesSchemaBundle getSeriesSchemaBundle() {
        return workSeriesSchemaBundle;
    }

    public void setSeriesSchemaBundle(WorkSeriesSchemaBundle workSeriesSchemaBundle) {
        this.workSeriesSchemaBundle = workSeriesSchemaBundle;
    }

    public WorkSeriesBundleAssignment(Organization organization, @Nullable WorkSeriesSchemaBundle workSeriesSchemaBundle) {
        this.organization = organization;
        this.workSeriesSchemaBundle = workSeriesSchemaBundle;
        organization.setWorkSeriesBundleAssignment(this);
        if (workSeriesSchemaBundle != null) workSeriesSchemaBundle.getWorkSeriesBundleAssignments().add(this);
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
    public Organization getEntityA() {
        return getOrganization();
    }

    @Override
    public WorkSeriesSchemaBundle getEntityB() {
        return getSeriesSchemaBundle();
    }

    @Override
    public WorkSeriesBundleAssignmentDto convertToDto() {
        return WorkSeriesBundleAssignmentDto.extract(this);
    }
}