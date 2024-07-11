package com.futuredyme.Dto.DataSummaries.Feasibility;

import com.futuredyme.Dto.DataSummaries.Feasibility.Interfaces.BaseReportItemDto;
import com.futuredyme.Dto.DataSummaries.Feasibility.Interfaces.HasResidual;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification.BandwidthFeasibilityLayer;
import org.javatozod.GenerateZodSchema;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Objects;

/**
 * DTO for {@link BandwidthFeasibilityLayer}
 */
@GenerateZodSchema
public record BandwidthFeasibilityLayerDto(Long id, Long taskTypeClassificationFeasibilityId, Integer layerOrdinal,
                                           List<BandwidthFeasibilityLayerItemDto> bandwidthFeasibilityLayerItems,
                                           int residual,
                                           boolean passes) implements Serializable, BaseReportItemDto, HasResidual {
    @Serial
    private static final long serialVersionUID = 0L;

    /**
     *
     */
    public BandwidthFeasibilityLayerDto {
    }

    @Override
    public String getItemType() {
        return "bandwidthFeasibilityLayer";
    }

    @Override
    public String toString() {
        return "BandwidthFeasibilityLayerDto[" +
                "id=" + id + ", " +
                "taskTypeClassificationFeasibilityId=" + taskTypeClassificationFeasibilityId + ", " +
                "layerOrdinal=" + layerOrdinal + ", " +
                "bandwidthFeasibilityLayerItems=" + bandwidthFeasibilityLayerItems + ", " +
                "residual=" + residual + ", " +
                "passes=" + passes + ']';
    }

}