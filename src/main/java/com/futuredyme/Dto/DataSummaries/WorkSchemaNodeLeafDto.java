package com.futuredyme.Dto.DataSummaries;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.EntityViews.WorkSchemaNode.WorkSchemaNodeLeaf;

import java.io.Serializable;

/**
 * DTO for {@link WorkSchemaNodeLeaf}
 */
public record WorkSchemaNodeLeafDto(Long id, Long workProjectSeriesSchemaId, Double numberNeeded,
                                    Long rootId) implements Serializable, DtoWrapper<WorkSchemaNodeLeaf, WorkSchemaNodeLeafDto, Long> {
    @Override
    public WorkSchemaNodeLeafDto unWrapDto() {
        return this;
    }

    @Override
    public Long getId() {
        return id();
    }
}