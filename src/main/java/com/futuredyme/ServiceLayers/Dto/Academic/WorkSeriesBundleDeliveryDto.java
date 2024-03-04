package com.futuredyme.ServiceLayers.Dto.Academic;

import com.futuredyme.Data.Generic.Scheduling.Series.Bundle.WorkSeriesBundleDelivery;
import com.futuredyme.Data.Generic.Scheduling.Series.Bundle.WorkSeriesBundleItem;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.WorkProjectSeriesSchema;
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
    private final WorkSeriesSchemaBundleLeanDto workSeriesSchemaBundle;

    public WorkSeriesBundleDeliveryDto(Long id, Long partyId, WorkSeriesSchemaBundleLeanDto workSeriesSchemaBundle) {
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
        WorkSeriesBundleDeliveryDto entity = (WorkSeriesBundleDeliveryDto) o;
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

    public static WorkSeriesBundleDeliveryDto extract(WorkSeriesBundleDelivery workSeriesBundleDelivery) {
        List<WorkSeriesBundleItem> itemList = workSeriesBundleDelivery.getSeriesSchemaBundle().getWorkSeriesBundleItems();
        List<String> strings = WorkSeriesSchemaBundleLeanDto.getStrings(itemList);
        WorkSeriesSchemaBundleLeanDto workSeriesSchemaBundleLeanDto = new WorkSeriesSchemaBundleLeanDto(workSeriesBundleDelivery.getSeriesSchemaBundle().getId(), workSeriesBundleDelivery.getSeriesSchemaBundle().getName(), strings);
        return new WorkSeriesBundleDeliveryDto(
                workSeriesBundleDelivery.getId(),
                workSeriesBundleDelivery.getParty().getId(),
                workSeriesSchemaBundleLeanDto
        );
    }
}