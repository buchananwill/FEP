package com.futuredyme.ServiceLayers.AcademicScheduling.Dto;

import com.futuredyme.Data.Generic.Scheduling.Series.Bundle.WorkSeriesBundleItem;
import com.futuredyme.Data.Generic.Scheduling.Series.Bundle.WorkSeriesSchemaBundle;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * DTO for {@link WorkSeriesSchemaBundle}
 */
@GenerateZodSchema
public class WorkSeriesSchemaBundleLeanDto implements Serializable {
    private final Long id;
    private final List<String> workProjectSeriesSchemaIds;

    public WorkSeriesSchemaBundleLeanDto(Long id, List<WorkProjectSeriesSchema> workProjectSeriesSchemaIds) {
        this.id = id;
        this.workProjectSeriesSchemaIds = workProjectSeriesSchemaIds.stream().map(WorkProjectSeriesSchema::getId).map(UUID::toString).toList();
    }

    public Long getId() {
        return id;
    }

    public List<String> getWorkProjectSeriesSchemaIds() {
        return workProjectSeriesSchemaIds;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WorkSeriesSchemaBundleLeanDto entity = (WorkSeriesSchemaBundleLeanDto) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.workProjectSeriesSchemaIds, entity.workProjectSeriesSchemaIds);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, workProjectSeriesSchemaIds);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "workSeriesBundleItemWorkProjectSeriesSchemas = " + workProjectSeriesSchemaIds + ")";
    }

    public static WorkSeriesSchemaBundleLeanDto extract(Map.Entry<WorkSeriesSchemaBundle, List<WorkSeriesBundleItem>> workSeriesSchemaBundleListEntry) {
        return new WorkSeriesSchemaBundleLeanDto(
                workSeriesSchemaBundleListEntry.getKey().getId(),
                workSeriesSchemaBundleListEntry.getValue().stream()
                        .map(WorkSeriesBundleItem::getWorkProjectSeriesSchema)
                        .toList()
        );
    }
}