package com.futuredyme.EntityViews.time;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Time.CycleSlice;

import java.io.Serializable;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;

/**
 * DTO for {@link CycleSubspanGroupView}
 */
public record CycleSubspanGroupViewDto(
        Long id,
        LocalTime groupStartTime,
        LocalTime groupEndTime,
        Long cycleId,
        Integer zeroIndexedCycleDay) implements Serializable, DtoWrapper<CycleSubspanGroupView, CycleSubspanGroupViewDto, Long>, LongIdentifiable, CycleSlice {
    public static CycleSubspanGroupViewDto extract(CycleSubspanGroupView cycleSubspanGroupView) {
        return new CycleSubspanGroupViewDto(
                cycleSubspanGroupView.getId(),
                cycleSubspanGroupView.getGroupStartTime(),
                cycleSubspanGroupView.getGroupEndTime(),
                cycleSubspanGroupView.getCycle().getId(),

                cycleSubspanGroupView.getZeroIndexedCycleDay()
        );
    }



    @Override
    public CycleSubspanGroupViewDto unWrapDto() {
        return this;
    }

    @Override
    public Long getId() {
        return id();
    }

    @Override
    public LocalTime getStartTime() {
        return groupStartTime;
    }

    @Override
    public int getCycleDay() {
        return zeroIndexedCycleDay;
    }

    @Override
    public LocalTime getEndTime() {
        return groupEndTime;
    }


}