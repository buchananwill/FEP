package com.futuredyme.Scheduling.Cache;

import com.futuredyme.Dto.Time.SpecialRead.CycleSubspanGroupIndexDto;

import java.util.List;
import java.util.Map;

public interface TimetableQueryInterface {
    Integer getNextIdealCycleSubspan();

    double getPhaseDifference(int period1ZeroIndexed, Integer period2ZeroIndexed);

    CycleSubspanGroupIndexDto getCycleSubspanGroupIndexDto(Long cycleSubspanGroupId);

    Map<Integer, List<CycleSubspanGroupIndexDto>> getCacheOfSmallerCycleSubspanGroups(Integer cycleSubspanGroupIndex);

    CycleSubspanGroupIndexDto[] getAllCycleSubspanGroupIndexDtos();

    int getCycleSubspanGroupIndexCount();

    CycleSubspanGroupIndexDto getCycleSubspanGroupIndexDto(int index);
}
