package com.futuredyme.ServiceLayers.AcademicScheduling.Dto;

import com.futuredyme.Data.Generic.ServiceScheduling.Schema.WorkProjectSeriesDelivery;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.Objects;

/**
 * DTO for {@link WorkProjectSeriesDelivery}
 */
@GenerateZodSchema
public class WorkProjectSeriesDeliveryDto implements Serializable {
    private final Long id;
    private final Long partyId;
    private final WorkProjectSeriesSchemaDto workProjectSeriesSchema;

    public WorkProjectSeriesDeliveryDto(Long id, Long partyId, WorkProjectSeriesSchemaDto workProjectSeriesSchema) {
        this.id = id;
        this.partyId = partyId;
        this.workProjectSeriesSchema = workProjectSeriesSchema;
    }

    public Long getId() {
        return id;
    }

    public Long getPartyId() {
        return partyId;
    }

    public WorkProjectSeriesSchemaDto getWorkProjectSeriesSchema() {
        return workProjectSeriesSchema;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WorkProjectSeriesDeliveryDto entity = (WorkProjectSeriesDeliveryDto) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.partyId, entity.partyId) &&
                Objects.equals(this.workProjectSeriesSchema, entity.workProjectSeriesSchema);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, partyId, workProjectSeriesSchema);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "partyId = " + partyId + ", " +
                "workProjectSeriesSchema = " + workProjectSeriesSchema + ")";
    }

    public static WorkProjectSeriesDeliveryDto extract(WorkProjectSeriesDelivery workProjectSeriesDelivery) {
        return new WorkProjectSeriesDeliveryDto(
                workProjectSeriesDelivery.getId(),
                workProjectSeriesDelivery.getParty().getId(),
                WorkProjectSeriesSchemaDto.extract(workProjectSeriesDelivery.getWorkProjectSeriesSchema())
        );
    }
}