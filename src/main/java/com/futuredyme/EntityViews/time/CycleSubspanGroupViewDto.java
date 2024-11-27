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
        List<CycleSubspanJoinViewLeanDto> cycleSubspanJoinViewLeanDtos,
        Integer zeroIndexedCycleDay) implements Serializable, DtoWrapper<CycleSubspanGroupView, CycleSubspanGroupViewDto, Long>, LongIdentifiable, CycleSlice {
    public static CycleSubspanGroupViewDto extract(CycleSubspanGroupView cycleSubspanGroupView) {
        return new CycleSubspanGroupViewDto(
                cycleSubspanGroupView.getId(),
                cycleSubspanGroupView.getGroupStartTime(),
                cycleSubspanGroupView.getGroupEndTime(),
                cycleSubspanGroupView.getCycle().getId(),
                cycleSubspanGroupView.getCycleSubspanElements().stream().sorted(Comparator.comparing(CycleSubspanJoinView::getJoinOrdinal)).map(CycleSubspanJoinViewLeanDto::extract).toList(),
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

    /**
     * DTO for {@link CycleSubspanJoinView}
     */
    public record CycleSubspanJoinViewLeanDto(Long id, Long cycleSubspanId, Integer joinOrdinal, Long cycleSubspanGroupId) implements Serializable {
        public static CycleSubspanJoinViewLeanDto extract(CycleSubspanJoinView cycleSubspanJoinView) {
            return new CycleSubspanJoinViewLeanDto(
                    cycleSubspanJoinView.getId(),
                    cycleSubspanJoinView.getCycleSubspanId(),
                    cycleSubspanJoinView.getJoinOrdinal(),
                    cycleSubspanJoinView.getCycleSubspanGroupView().getId()
            );
        }
    }
}