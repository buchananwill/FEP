package com.futuredyme.Entities.Scheduling.Series.Bundle;

import com.futuredyme.Dto.Generic.Primary.WorkSeriesSchemaBundleDto;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Dto.Interfaces.IntersectionDto;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/**
 * DTO for {@link WorkSeriesBundleItem}
 */
@GenerateZodSchema
public class WorkSeriesBundleItemDto implements Serializable, DtoWrapper<WorkSeriesBundleItem, WorkSeriesBundleItemDto, Long>, IntersectionDto<Long, UUID> {
    private final Long id;
    private final Double priorityFactor;
    private final UUID workProjectSeriesSchemaId;
    private final Long workSeriesSchemaBundleId;

    public WorkSeriesBundleItemDto(Long id, Double priorityFactor, UUID workProjectSeriesSchemaId, Long workSeriesSchemaBundleId) {
        this.id = id;
        this.priorityFactor = priorityFactor;
        this.workProjectSeriesSchemaId = workProjectSeriesSchemaId;
        this.workSeriesSchemaBundleId = workSeriesSchemaBundleId;
    }

    public Long getId() {
        return id;
    }

    public Double getPriorityFactor() {
        return priorityFactor;
    }

    public UUID getWorkProjectSeriesSchemaId() {
        return workProjectSeriesSchemaId;
    }

    public Long getWorkSeriesSchemaBundleId() {
        return workSeriesSchemaBundleId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WorkSeriesBundleItemDto entity = (WorkSeriesBundleItemDto) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.priorityFactor, entity.priorityFactor) &&
                Objects.equals(this.workProjectSeriesSchemaId, entity.workProjectSeriesSchemaId) &&
                Objects.equals(this.workSeriesSchemaBundleId, entity.workSeriesSchemaBundleId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, priorityFactor, workProjectSeriesSchemaId, workSeriesSchemaBundleId);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "priorityFactor = " + priorityFactor + ", " +
                "workProjectSeriesSchemaId = " + workProjectSeriesSchemaId + ", " +
                "workSeriesSchemaBundleId = " + workSeriesSchemaBundleId + ")";
    }

    @Override
    public WorkSeriesBundleItemDto unWrapDto() {
        return this;
    }

    @Override
    public Long getIdEntityA() {
        return getWorkSeriesSchemaBundleId();
    }

    @Override
    public UUID getIdEntityB() {
        return getWorkProjectSeriesSchemaId();
    }
}