package com.futuredyme.EntityViews.time;

import com.futuredyme.Dto.Interfaces.DtoWrapper;

import java.io.Serializable;

/**
 * DTO for {@link CycleSubspanIndex}
 */
public record CycleSubspanIndexDto(Long id, Integer cycleSubspanIndex, Long cycleId) implements Serializable, DtoWrapper<CycleSubspanIndex, CycleSubspanIndexDto, Long> {
    @Override
    public CycleSubspanIndexDto unWrapDto() {
        return this;
    }

    @Override
    public Long getId() {
        return id;
    }
}