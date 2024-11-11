package com.futuredyme.Entities.Scheduling.Series.SchemaGraph;

import com.futuredyme.Dto.Generic.Tertiary.WorkSchemaNodeAssignmentDto;
import com.futuredyme.Entities.Interfaces.IdSettable;
import com.futuredyme.Entities.Interfaces.IntersectionEntityRead;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Party.Organization.Organization;
import jakarta.annotation.Nullable;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Setter
@Entity
@Table(name = "work_schema_node_assignment")
@Audited
public class WorkSchemaNodeAssignment implements IntersectionEntityRead<Organization, Long>, SelfSerializing<WorkSchemaNodeAssignment, WorkSchemaNodeAssignmentDto, Long>, IdSettable<Long> {
    @Getter
    @Id
    @Column(name = "organization_id", nullable = false)
    private Long id;

    @Getter
    @OneToOne(optional = false)
    @JoinColumn(name = "organization_id")
    @MapsId
    private Organization organization;

    @Column(name = "work_schema_node_id", nullable = true)
    private Long workSchemaNodeId;

    @Nullable
    public Long getWorkSchemaNodeId() {
        return workSchemaNodeId;
    }


    public WorkSchemaNodeAssignment(Organization organization, Long workSchemaNode) {
        this.organization = organization;
        this.workSchemaNodeId = workSchemaNode;
        organization.setWorkSchemaNodeAssignment(this);
    }

    protected WorkSchemaNodeAssignment() {
    }

    @Override
    public Organization getEntityA() {
        return getOrganization();
    }

    @Override
    public Long getEntityB() {
        return getWorkSchemaNodeId();
    }

    @Override
    public WorkSchemaNodeAssignmentDto convertToDto() {
        return WorkSchemaNodeAssignmentDto.extract(this);
    }
}