package com.futuredyme.Entities.Scheduling.Series.Project;

import com.futuredyme.Dto.Generic.WorkProjectAssignmentDto;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkSchema;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
@NamedEntityGraph(
        name = WorkProjectAssignment.GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "workProject", subgraph = "workProjectSeries.subgraph"),
                @NamedAttributeNode(value = "organization", subgraph = "organization.subgraph"),
                @NamedAttributeNode(value = "sourceNode")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "workProjectSeries.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode("schedule"),
                                @NamedAttributeNode(value = "workTaskSeries", subgraph = "workTaskSeries.subgraph"),
                                @NamedAttributeNode("workSchema"),
                                @NamedAttributeNode("completedStatus")

                        }
                ),
                @NamedSubgraph(
                        name = "workTaskSeries.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode("workType"),
                                @NamedAttributeNode(value = "cycleSubspanGroup", subgraph = "cycleSubspanGroup.subgraph"),
                                @NamedAttributeNode(value = "workTaskSeriesUnits", subgraph = "workTaskSeriesUnits.subgraph")
                        }
                ),
                @NamedSubgraph(
                        name = "cycleSubspanGroup.subgraph",
                        attributeNodes = {
                        }
                ),
                @NamedSubgraph(
                        name = "workTaskSeriesUnits.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode("schedule"),
                                @NamedAttributeNode("cycleSubspan")
                        }
                ),
                @NamedSubgraph(
                        name = "organization.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode("workSchemaNodeAssignment"),
                                @NamedAttributeNode(value = "type", subgraph = "organizationType.Subgraph"),
                        }
                ),
                @NamedSubgraph(
                        name = "organizationType.Subgraph",
                        attributeNodes = {
                                @NamedAttributeNode("name")
                        }
                )
        }
)
@Entity
@Table(name = "work_project_series_assignment")
@Audited
public class WorkProjectAssignment implements SelfSerializing<WorkProjectAssignment, WorkProjectAssignmentDto, Long> {
    public static final String PASCAL_CASE = "WorkProjectSeriesAssignment";
    public static final String GRAPH = "WorkProjectSeriesAssignment.withWorkProjectSeries";
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "source_node_id", nullable = false)
    private WorkSchemaNode sourceNode;

    @OneToOne(optional = false, orphanRemoval = true, fetch = FetchType.EAGER)
    @JoinColumn(nullable = false, name = "work_project_series_id")
    private WorkProject workProject;

    @ManyToOne(optional = false)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    protected WorkProjectAssignment() {
    }

    public WorkProjectAssignment(WorkProject workProject, Organization organization, WorkSchemaNode sourceNode) {
        validateAssignment(workProject, sourceNode);
        this.sourceNode = sourceNode;
        this.workProject = workProject;
        this.organization = organization;
    }

    private void validateAssignment(WorkProject workProject, WorkSchemaNode sourceNode) {
        WorkSchema workSchemaSourceNode = sourceNode.getWorkSchema();
        if (!workSchemaSourceNode.equals(workProject.getWorkSchema())) throw new IllegalArgumentException("Source Node Schema of assignment must match schema for this WorkProjectSeries");
    }

    public WorkProject getWorkProjectSeries() {
        return workProject;
    }

    public void setWorkProjectSeries(WorkProject workProject) {
        this.workProject = workProject;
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
    public WorkProjectAssignmentDto convertToDto() {
        return WorkProjectAssignmentDto.extract(this);
    }
}