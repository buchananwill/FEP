package com.futuredyme.Entities.Scheduling.Series.Project;

import com.futuredyme.Dto.Generic.WorkProjectSeriesAssignmentDto;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

@Entity
@Table(name = "work_project_series_assignment")
@Audited
public class WorkProjectSeriesAssignment implements SelfSerializing<WorkProjectSeriesAssignment, WorkProjectSeriesAssignmentDto, Long> {
    public static final String PASCAL_CASE = "WorkProjectSeriesAssignment";
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "source_node_id", nullable = false)
    private WorkSchemaNode sourceNode;

    @OneToOne(mappedBy = "workProjectSeriesAssignment", optional = false, orphanRemoval = true)
    @JoinColumn(nullable = false, name = "work_project_series_id")
    private WorkProjectSeries workProjectSeries;

    @ManyToOne(optional = false)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    protected WorkProjectSeriesAssignment() {
    }

    public WorkProjectSeriesAssignment(WorkProjectSeries workProjectSeries, Organization organization, WorkSchemaNode sourceNode) {
        this.sourceNode = sourceNode;
        this.workProjectSeries = workProjectSeries;
        this.organization = organization;
        workProjectSeries.setWorkProjectSeriesAssignment(this);
    }

    public WorkProjectSeries getWorkProjectSeries() {
        return workProjectSeries;
    }

    public void setWorkProjectSeries(WorkProjectSeries workProjectSeries) {
        this.workProjectSeries = workProjectSeries;
    }

    public Organization getOrganization() {
        return organization;
    }

    public void setOrganization(Organization organization) {
        this.organization = organization;
    }

    public WorkSchemaNode getSourceNode() {
        return sourceNode;
    }

    public void setSourceNode(WorkSchemaNode sourceNode) {
        this.sourceNode = sourceNode;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public WorkProjectSeriesAssignmentDto convertToDto() {
        return WorkProjectSeriesAssignmentDto.extract(this);
    }
}