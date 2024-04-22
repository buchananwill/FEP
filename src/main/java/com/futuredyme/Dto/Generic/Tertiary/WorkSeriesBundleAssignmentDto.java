package com.futuredyme.Dto.Generic.Tertiary;

import com.futuredyme.Dto.Generic.Primary.WorkSeriesSchemaBundleDto;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Dto.Interfaces.IntersectionDto;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesBundleAssignment;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesBundleItem;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.List;
import java.util.Objects;

/**
 * DTO for {@link WorkSeriesBundleAssignment}
 */
@GenerateZodSchema
public class WorkSeriesBundleAssignmentDto implements Serializable, DtoWrapper<WorkSeriesBundleAssignment, WorkSeriesBundleAssignmentDto, Long>, IntersectionDto<Long, Long> {
    private final Long id;
    private final Long organizationId;
    private final WorkSeriesSchemaBundleDto workSeriesSchemaBundle;

    public WorkSeriesBundleAssignmentDto(Long id, Long organizationId, WorkSeriesSchemaBundleDto workSeriesSchemaBundle) {
        this.id = id;
        this.organizationId = organizationId;
        this.workSeriesSchemaBundle = workSeriesSchemaBundle;
    }

    public Long getId() {
        return id;
    }

    public Long getOrganizationId() {
        return organizationId;
    }

    public WorkSeriesSchemaBundleDto getWorkSeriesSchemaBundle() {
        return workSeriesSchemaBundle;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WorkSeriesBundleAssignmentDto entity = (WorkSeriesBundleAssignmentDto) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.organizationId, entity.organizationId) &&
                Objects.equals(this.workSeriesSchemaBundle, entity.workSeriesSchemaBundle);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, organizationId, workSeriesSchemaBundle);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "partyId = " + organizationId + ", " +
                "workSeriesSchemaBundle = " + workSeriesSchemaBundle + ")";
    }

    public static WorkSeriesBundleAssignmentDto extract(WorkSeriesBundleAssignment workSeriesBundleAssignment) {
        List<WorkSeriesBundleItem> itemList = workSeriesBundleAssignment.getSeriesSchemaBundle().getWorkSeriesBundleItems();
        List<String> strings = WorkSeriesSchemaBundleDto.getStrings(itemList);
        WorkSeriesSchemaBundleDto workSeriesSchemaBundleDto = new WorkSeriesSchemaBundleDto(
                workSeriesBundleAssignment.getSeriesSchemaBundle().getId(),
                workSeriesBundleAssignment.getSeriesSchemaBundle().getName(),
                strings,
                itemList.stream().map(WorkSeriesBundleItem::convertToDto).toList(),
                workSeriesBundleAssignment.getSeriesSchemaBundle().getKnowledgeLevel().getName(),
                workSeriesBundleAssignment.getSeriesSchemaBundle().getKnowledgeLevel().getId(),
                workSeriesBundleAssignment.getSeriesSchemaBundle().getKnowledgeLevel().getLevelOrdinal()
        );
        return new WorkSeriesBundleAssignmentDto(
                workSeriesBundleAssignment.getId(),
                workSeriesBundleAssignment.getOrganization().getId(),
                workSeriesSchemaBundleDto
        );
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
    public Long getIdEntityB() {
        return workSeriesSchemaBundle.getId();
    }
}