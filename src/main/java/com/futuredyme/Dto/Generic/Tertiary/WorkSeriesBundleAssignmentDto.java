package com.futuredyme.Dto.Generic.Tertiary;

import com.futuredyme.Dto.Generic.Primary.WorkSeriesSchemaBundleDto;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Dto.Interfaces.IntersectionDto;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesBundleAssignment;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesBundleItem;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesSchemaBundle;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.*;

/**
 * DTO for {@link WorkSeriesBundleAssignment}
 */
@GenerateZodSchema
public class WorkSeriesBundleAssignmentDto implements Serializable, DtoWrapper<WorkSeriesBundleAssignment, WorkSeriesBundleAssignmentDto, Long>, IntersectionDto<Long, UUID> {
    private final Long id;
    private final Long organizationId;
    private final UUID workSeriesSchemaBundleId;

    public WorkSeriesBundleAssignmentDto(Long id, Long organizationId, WorkSeriesSchemaBundleDto workSeriesSchemaBundle) {
        this.id = id;
        this.organizationId = organizationId;
        this.workSeriesSchemaBundleId = Optional.ofNullable(workSeriesSchemaBundle).map(WorkSeriesSchemaBundleDto::getId).orElse(null);
    }

    public static WorkSeriesBundleAssignmentDto extract(WorkSeriesBundleAssignment workSeriesBundleAssignment) {
        List<WorkSeriesBundleItem> itemList = Optional.ofNullable(

        workSeriesBundleAssignment.getSeriesSchemaBundle()
        ).map(WorkSeriesSchemaBundle::getWorkSeriesBundleItems).orElseGet(ArrayList::new);
        List<String> strings = WorkSeriesSchemaBundleDto.getStrings(itemList);
        WorkSeriesSchemaBundleDto workSeriesSchemaBundleDto = workSeriesBundleAssignment.getSeriesSchemaBundle() != null ? new WorkSeriesSchemaBundleDto(
                workSeriesBundleAssignment.getSeriesSchemaBundle().getId(),
                workSeriesBundleAssignment.getSeriesSchemaBundle().getName(),
                strings,
                itemList.stream().map(WorkSeriesBundleItem::convertToDto).toList(),
                workSeriesBundleAssignment.getSeriesSchemaBundle().getKnowledgeLevel().convertToDto()
        ) : null;
        return new WorkSeriesBundleAssignmentDto(
                workSeriesBundleAssignment.getId(),
                workSeriesBundleAssignment.getOrganization().getId(),
                workSeriesSchemaBundleDto
        );
    }

    public UUID getWorkSeriesSchemaBundleId() {
        return workSeriesSchemaBundleId;
    }

    public Long getId() {
        return id;
    }

    public Long getOrganizationId() {
        return organizationId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, organizationId, workSeriesSchemaBundleId);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WorkSeriesBundleAssignmentDto entity = (WorkSeriesBundleAssignmentDto) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.organizationId, entity.organizationId) &&
                Objects.equals(this.workSeriesSchemaBundleId, entity.workSeriesSchemaBundleId);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "partyId = " + organizationId + ", " +
                "workSeriesSchemaBundleId = " + workSeriesSchemaBundleId + ")";
    }

    @Override
    public WorkSeriesBundleAssignmentDto unWrapDto() {
        return this;
    }

    @Override
    public Long getIdEntityA() {
        return organizationId;
    }

    @Override
    public UUID getIdEntityB() {
        return workSeriesSchemaBundleId;
    }
}