package com.futuredyme.Dto.Generic.Tertiary;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Dto.Interfaces.IntersectionDto;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNodeAssignment;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import org.javatozod.GenerateZodSchema;

import javax.annotation.Nullable;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;

/**
 * DTO for {@link WorkSchemaNodeAssignment}
 */
@GenerateZodSchema
public class WorkSchemaNodeAssignmentDto implements Serializable, DtoWrapper<WorkSchemaNodeAssignment, WorkSchemaNodeAssignmentDto, Long>, IntersectionDto<Long, Long>, LongIdentifiable {
    private final Long id;
    private final Long organizationId;
    @Nullable
    private final Long workSchemaNodeId;

    public WorkSchemaNodeAssignmentDto(Long id, Long organizationId, @Nullable Long workSchemaNodeId) {
        this.id = id;
        this.organizationId = organizationId;
        this.workSchemaNodeId = workSchemaNodeId;
    }

    public static WorkSchemaNodeAssignmentDto extract(WorkSchemaNodeAssignment workSchemaNodeAssignment) {

        return new WorkSchemaNodeAssignmentDto(
                workSchemaNodeAssignment.getId(),
                workSchemaNodeAssignment.getOrganization().getId(),
                Optional.ofNullable(workSchemaNodeAssignment.getWorkSchemaNode()).map(WorkSchemaNode::getId).orElse(null)
        );
    }

    public Long getWorkSchemaNodeId() {
        return workSchemaNodeId;
    }

    public Long getId() {
        return id;
    }

    public Long getOrganizationId() {
        return organizationId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, organizationId, workSchemaNodeId);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WorkSchemaNodeAssignmentDto entity = (WorkSchemaNodeAssignmentDto) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.organizationId, entity.organizationId) &&
                Objects.equals(this.workSchemaNodeId, entity.workSchemaNodeId);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "partyId = " + organizationId + ", " +
                "workSeriesSchemaBundleId = " + workSchemaNodeId + ")";
    }

    @Override
    public WorkSchemaNodeAssignmentDto unWrapDto() {
        return this;
    }

    @Override
    public Long getIdEntityA() {
        return organizationId;
    }

    @Override
    public Long getIdEntityB() {
        return workSchemaNodeId;
    }
}