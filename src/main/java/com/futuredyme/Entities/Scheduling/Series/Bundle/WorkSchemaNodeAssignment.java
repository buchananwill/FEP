package com.futuredyme.Entities.Scheduling.Series.Bundle;

import com.futuredyme.Dto.Generic.Tertiary.WorkNodeAssignmentDto;
import com.futuredyme.Entities.Interfaces.IdSettable;
import com.futuredyme.Entities.Interfaces.IntersectionEntityRead;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import jakarta.annotation.Nullable;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

@Entity
@Table(name = "work_schema_node_assignment")
@Audited
public class WorkSchemaNodeAssignment implements IntersectionEntityRead<Organization, WorkSchemaNode>, SelfSerializing<WorkSchemaNodeAssignment, WorkNodeAssignmentDto, Long>, IdSettable<Long> {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @OneToOne(optional = false)
    @JoinColumn(name = "organization_id")
    private Organization organization;

    @ManyToOne
    @JoinColumn(name = "work_schema_node_id")
    private WorkSchemaNode workSchemaNode;

    public WorkSchemaNode getWorkSchemaNode() {
        return workSchemaNode;
    }

    public void setWorkSchemaNode(@Nullable WorkSchemaNode workSchemaNode) {
        if (workSchemaNode == null) {
            this.workSchemaNode = null;
            return;
        }
        if (workSchemaNode.isUniqueRoot())
            this.workSchemaNode = workSchemaNode;
        else throw new IllegalArgumentException("WorkSchemaNode must be root node.");
    }

    public WorkSchemaNodeAssignment(Organization organization, WorkSchemaNode workSchemaNode) {
        this.organization = organization;
        this.workSchemaNode = workSchemaNode;
        organization.setWorkSchemaNodeAssignment(this);
        if (workSchemaNode != null) workSchemaNode.getWorkSchemaNodeAssignments().add(this);
    }

    protected WorkSchemaNodeAssignment() {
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
    public WorkSchemaNode getEntityB() {
        return getWorkSchemaNode();
    }

    @Override
    public WorkNodeAssignmentDto convertToDto() {
        return WorkNodeAssignmentDto.extract(this);
    }
}