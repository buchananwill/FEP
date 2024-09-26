package com.futuredyme.EntityViews.time;

import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;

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
        List<CycleSubspanJoinViewLeanDto> cycleSubspanJoinViewLeanDtos
) implements Serializable, DtoWrapper<CycleSubspanGroupView, CycleSubspanGroupViewDto, Long>, LongIdentifiable {
    public static CycleSubspanGroupViewDto extract(CycleSubspanGroupView cycleSubspanGroupView) {
        return new CycleSubspanGroupViewDto(
                cycleSubspanGroupView.getId(),
                cycleSubspanGroupView.getGroupStartTime(),
                cycleSubspanGroupView.getGroupEndTime(),
                cycleSubspanGroupView.getCycle().getId(),
                cycleSubspanGroupView.getCycleSubspanElements().stream().sorted(Comparator.comparing(CycleSubspanJoinView::getJoinOrdinal)).map(CycleSubspanJoinViewLeanDto::extract).toList()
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