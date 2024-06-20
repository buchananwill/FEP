package com.futuredyme.Dto.Generic.Tertiary;

import com.futuredyme.Dto.Generic.Primary.WorkSeriesSchemaBundleDto;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Dto.Interfaces.IntersectionDto;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSchemaNodeAssignment;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesBundleItem;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesSchemaBundle;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.*;
import java.util.function.Function;

/**
 * DTO for {@link WorkSchemaNodeAssignment}
 */
@GenerateZodSchema
public class WorkNodeAssignmentDto implements Serializable, DtoWrapper<WorkSchemaNodeAssignment, WorkNodeAssignmentDto, Long>, IntersectionDto<Long, Long> {
    private final Long id;
    private final Long organizationId;
    private final Long workSchemaNodeId;

    public WorkNodeAssignmentDto(Long id, Long organizationId, Long workSchemaNodeId) {
        this.id = id;
        this.organizationId = organizationId;
        this.workSchemaNodeId = workSchemaNodeId;
    }

    public static WorkNodeAssignmentDto extract(WorkSchemaNodeAssignment workSchemaNodeAssignment) {

        return new WorkNodeAssignmentDto(
                workSchemaNodeAssignment.getId(),
                workSchemaNodeAssignment.getOrganization().getId(),
                Optional.of(workSchemaNodeAssignment.getWorkSchemaNode()).map(WorkSchemaNode::getId).orElse(null)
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
        WorkNodeAssignmentDto entity = (WorkNodeAssignmentDto) o;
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
    public WorkNodeAssignmentDto unWrapDto() {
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