package com.futuredyme.Dto.ScheduleBom;

import com.futuredyme.Dto.Time.SpecialRead.CycleSubspanGroupIndexDto;
import lombok.Getter;

import java.util.Arrays;
import java.util.Collection;

public class CycleData {

    @Getter
    private final CycleSubspanGroupIndexDto[] cycleSubspanGroupIndexDtos;

    public CycleData(CycleSubspanGroupIndexDto[] cycleSubspanGroupIndexDtos) {
        this.cycleSubspanGroupIndexDtos = Arrays.copyOf(cycleSubspanGroupIndexDtos, cycleSubspanGroupIndexDtos.length);
    }

    public int getCycleSubspanArrayLength() {
        return Arrays.stream(getCycleSubspanGroupIndexDtos()).map(CycleSubspanGroupIndexDto::getCycleSubspanIndexIntSetZeroIndexed).flatMap(Collection::stream).mapToInt(Integer::intValue).max().orElse(0)+1;
    }
}
