package com.futuredyme.ServiceLayers.Dto.Generic.Secondary;

import com.futuredyme.Data.Generic.Interfaces.CollectionDto;
import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;
import com.futuredyme.Data.Generic.Interfaces.Nameable;
import com.futuredyme.Data.Generic.Scheduling.Series.Bundle.WorkSeriesBundleItem;
import com.futuredyme.Data.Generic.Scheduling.Series.Bundle.WorkSeriesSchemaBundle;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.ServiceLayers.Dto.Interfaces.DtoWrapper;
import org.javatozod.GenerateZodSchema;
import org.jetbrains.annotations.NotNull;

import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * DTO for {@link WorkSeriesSchemaBundle}
 */
@GenerateZodSchema
public class WorkSeriesSchemaBundleLeanDto implements Serializable, Nameable, LongIdentifiable, DtoWrapper<WorkSeriesSchemaBundle, WorkSeriesSchemaBundleLeanDto, Long>, CollectionDto<UUID> {
    private final Long id;

    private final List<String> workProjectSeriesSchemaIds;

    @Override
    public void setName(String name) {
        this.name = name;
    }

    private String name;



    public WorkSeriesSchemaBundleLeanDto(
            Long id,
            String name,
            List<String> workProjectSeriesSchemaIds
    ) {
        this.id = id;
        this.name = name;
        this.workProjectSeriesSchemaIds = workProjectSeriesSchemaIds;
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
        List<String> stringIdList = getStrings(workSeriesSchemaBundleListEntry.getValue());
        return new WorkSeriesSchemaBundleLeanDto(
                workSeriesSchemaBundleListEntry.getKey().getId(),
                workSeriesSchemaBundleListEntry.getKey().getName(),
                stringIdList
        );
    }

    @NotNull
    public static List<String> getStrings(List<WorkSeriesBundleItem> workSeriesSchemaBundleListEntry) {
        return workSeriesSchemaBundleListEntry.stream()
                .map(WorkSeriesBundleItem::getWorkProjectSeriesSchema)
                .map(WorkProjectSeriesSchema::getId).map(UUID::toString).toList();
    }

    public static WorkSeriesSchemaBundleLeanDto extract(WorkSeriesSchemaBundle workSeriesSchemaBundle) {
        return new WorkSeriesSchemaBundleLeanDto(
                workSeriesSchemaBundle.getId(),
                workSeriesSchemaBundle.getName(),
                getStrings(workSeriesSchemaBundle.getWorkSeriesBundleItems())
        );
    }

    public String getName() {
        return name;
    }

    @Override
    public WorkSeriesSchemaBundleLeanDto unWrapDto() {
        return this;
    }

    @Override
    public List<UUID> getElementIdList() {
        return workProjectSeriesSchemaIds.stream().map(UUID::fromString).toList();
    }
}