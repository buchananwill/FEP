package com.futuredyme.ServiceLayers.AcademicScheduling.Dto;

import com.futuredyme.Data.Generic.Scheduling.Series.Bundle.WorkSeriesBundleDelivery;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.util.List;
import java.util.Objects;

/**
 * DTO for {@link WorkSeriesBundleDelivery}
 */
@GenerateZodSchema
public class WorkSeriesBundleDeliveryDto implements Serializable {
    private final Long id;
    private final Long partyId;

    private final Long workSeriesSchemaBundleId;
    private final List<WorkProjectSeriesSchemaDto> workProjectSeriesSchemaDtos;

    public WorkSeriesBundleDeliveryDto(Long id, Long partyId, Long workSeriesSchemaBundleId, List<WorkProjectSeriesSchemaDto> workProjectSeriesSchema) {
        this.id = id;
        this.partyId = partyId;
        this.workSeriesSchemaBundleId = workSeriesSchemaBundleId;
        this.workProjectSeriesSchemaDtos = workProjectSeriesSchema;
    }

    public Long getId() {
        return id;
    }

    public Long getPartyId() {
        return partyId;
    }

    public List<WorkProjectSeriesSchemaDto> getWorkProjectSeriesSchemaDtos() {
        return workProjectSeriesSchemaDtos;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        WorkSeriesBundleDeliveryDto entity = (WorkSeriesBundleDeliveryDto) o;
        return Objects.equals(this.id, entity.id) &&
                Objects.equals(this.partyId, entity.partyId) &&
                Objects.equals(this.workProjectSeriesSchemaDtos, entity.workProjectSeriesSchemaDtos);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, partyId, workProjectSeriesSchemaDtos);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "(" +
                "id = " + id + ", " +
                "partyId = " + partyId + ", " +
                "workProjectSeriesSchema = " + workProjectSeriesSchemaDtos + ")";
    }

    public static WorkSeriesBundleDeliveryDto extract(WorkSeriesBundleDelivery workSeriesBundleDelivery) {
        return new WorkSeriesBundleDeliveryDto(
                workSeriesBundleDelivery.getId(),
                workSeriesBundleDelivery.getParty().getId(),
                workSeriesBundleDelivery.getSeriesSchemaBundle().getId(),
                workSeriesBundleDelivery.getSeriesSchemaBundle().getWorkSeriesBundleItems().stream().map(item -> WorkProjectSeriesSchemaDto.extract(item.getWorkProjectSeriesSchema())).toList()
        );
    }

    public Long getWorkSeriesSchemaBundleId() {
        return workSeriesSchemaBundleId;
    }
}