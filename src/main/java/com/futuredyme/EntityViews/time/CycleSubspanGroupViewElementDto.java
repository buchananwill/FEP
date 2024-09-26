package com.futuredyme.EntityViews.time;

import com.futuredyme.Dto.Interfaces.DtoWrapper;

import java.io.Serializable;
import java.time.LocalTime;

/**
 * DTO for {@link CycleSubspanJoinView}
 */
public record CycleSubspanGroupViewElementDto(
        Long id,
        Long cycleSubspanId,
        LocalTime startTime,
        LocalTime endTime,
        Integer zeroIndexedCycleDay,
        Long cycleSubspanGroupViewId,
        Integer joinOrdinal,
        Long cycleId) implements Serializable, DtoWrapper<CycleSubspanJoinView, CycleSubspanGroupViewElementDto, Long> {
    public static CycleSubspanGroupViewElementDto extract(CycleSubspanJoinView cycleSubspanJoinView) {
        return new CycleSubspanGroupViewElementDto(
                cycleSubspanJoinView.getId(),
                cycleSubspanJoinView.getCycleSubspanId(),
                cycleSubspanJoinView.getStartTime(),
                cycleSubspanJoinView.getEndTime(),
                cycleSubspanJoinView.getZeroIndexedCycleDay(),
                cycleSubspanJoinView.getCycleSubspanGroupView().getId(),
                cycleSubspanJoinView.getJoinOrdinal(),
                cycleSubspanJoinView.getCycle().getId()
        );
    }

    @Override
    public CycleSubspanGroupViewElementDto unWrapDto() {
        return this;
    }

    @Override
    public Long getId() {
        return id();
    }
}