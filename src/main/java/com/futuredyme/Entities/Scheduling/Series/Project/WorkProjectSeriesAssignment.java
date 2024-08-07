package com.futuredyme.Entities.Scheduling.Series.Project;

import com.futuredyme.Dto.Generic.WorkProjectSeriesAssignmentDto;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
@NamedEntityGraph(
        name = WorkProjectSeriesAssignment.GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "workProjectSeries", subgraph = "workProjectSeries.subgraph"),
                @NamedAttributeNode(value = "organization", subgraph = "organization.subgraph"),
                @NamedAttributeNode(value = "sourceNode")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "workProjectSeries.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode("schedule"),
                                @NamedAttributeNode(value = "workTaskSeries", subgraph = "workTaskSeries.subgraph"),
                                @NamedAttributeNode("workProjectSeriesSchema"),
                                @NamedAttributeNode("completedStatus")

                        }
                ),
                @NamedSubgraph(
                        name = "workTaskSeries.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode("workTaskType"),
                                @NamedAttributeNode(value = "cycleSubspanGroup", subgraph = "cycleSubspanGroup.subgraph"),
                                @NamedAttributeNode("providerRole"),
                                @NamedAttributeNode(value = "workTaskSeriesUnits", subgraph = "workTaskSeriesUnits.subgraph")
                        }
                ),
                @NamedSubgraph(
                        name = "cycleSubspanGroup.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode("size"),
                        }
                ),
                @NamedSubgraph(
                        name = "workTaskSeriesUnits.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode("schedule"),
                                @NamedAttributeNode("cycleSubspan"),
                                @NamedAttributeNode("party")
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
public class WorkProjectSeriesAssignment implements SelfSerializing<WorkProjectSeriesAssignment, WorkProjectSeriesAssignmentDto, Long> {
    public static final String PASCAL_CASE = "WorkProjectSeriesAssignment";
    public static final String GRAPH = "WorkProjectSeriesAssignment.withWorkProjectSeries";
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "source_node_id", nullable = false)
    private WorkSchemaNode sourceNode;

    @OneToOne(optional = false, orphanRemoval = true, cascade = CascadeType.PERSIST, fetch = FetchType.EAGER)
    @JoinColumn(nullable = false, name = "work_project_series_id")
    private WorkProjectSeries workProjectSeries;

    @ManyToOne(optional = false)
    @JoinColumn(name = "organization_id", nullable = false)
    private Organization organization;

    protected WorkProjectSeriesAssignment() {
    }

    public WorkProjectSeriesAssignment(WorkProjectSeries workProjectSeries, Organization organization, WorkSchemaNode sourceNode) {
        validateAssignment(workProjectSeries, sourceNode);
        this.sourceNode = sourceNode;
        this.workProjectSeries = workProjectSeries;
        this.organization = organization;
    }

    private void validateAssignment(WorkProjectSeries workProjectSeries, WorkSchemaNode sourceNode) {
        WorkProjectSeriesSchema workProjectSeriesSchemaSourceNode = sourceNode.getWorkProjectSeriesSchema();
        if (!workProjectSeriesSchemaSourceNode.equals(workProjectSeries.getWorkProjectSeriesSchema())) throw new IllegalArgumentException("Source Node Schema of assignment must match schema for this WorkProjectSeries");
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