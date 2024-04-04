package com.futuredyme.ServiceLayers.Dto.Generic.Secondary;

import com.futuredyme.Data.Generic.Scheduling.Series.Bundle.WorkSeriesBundleAssignment;
import com.futuredyme.Data.Generic.Scheduling.Series.Bundle.WorkSeriesBundleItem;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.List;
import java.util.Objects;

/**
 * DTO for {@link WorkSeriesBundleAssignment}
 */
@GenerateZodSchema
public class WorkSeriesBundleAssignmentDto implements Serializable {
    private final Long id;
    private final Long partyId;
    private final WorkSeriesSchemaBundleLeanDto workSeriesSchemaBundle;

    public WorkSeriesBundleAssignmentDto(Long id, Long partyId, WorkSeriesSchemaBundleLeanDto workSeriesSchemaBundle) {
        this.id = id;
        this.partyId = partyId;
        this.workSeriesSchemaBundle = workSeriesSchemaBundle;
    }

    public Long getId() {
        return id;
    }

    public Long getPartyId() {
        return partyId;
    }

    public WorkSeriesSchemaBundleLeanDto getWorkSeriesSchemaBundle() {
        return workSeriesSchemaBundle;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WorkSeriesBundleAssignmentDto entity = (WorkSeriesBundleAssignmentDto) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.partyId, entity.partyId) &&
                Objects.equals(this.workSeriesSchemaBundle, entity.workSeriesSchemaBundle);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, partyId, workSeriesSchemaBundle);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "partyId = " + partyId + ", " +
                "workSeriesSchemaBundle = " + workSeriesSchemaBundle + ")";
    }

    public static WorkSeriesBundleAssignmentDto extract(WorkSeriesBundleAssignment workSeriesBundleAssignment) {
        List<WorkSeriesBundleItem> itemList = workSeriesBundleAssignment.getSeriesSchemaBundle().getWorkSeriesBundleItems();
        List<String> strings = WorkSeriesSchemaBundleLeanDto.getStrings(itemList);
        WorkSeriesSchemaBundleLeanDto workSeriesSchemaBundleLeanDto = new WorkSeriesSchemaBundleLeanDto(workSeriesBundleAssignment.getSeriesSchemaBundle().getId(), workSeriesBundleAssignment.getSeriesSchemaBundle().getName(), strings);
        return new WorkSeriesBundleAssignmentDto(
                workSeriesBundleAssignment.getId(),
                workSeriesBundleAssignment.getOrganization().getId(),
                workSeriesSchemaBundleLeanDto
        );
    }
}