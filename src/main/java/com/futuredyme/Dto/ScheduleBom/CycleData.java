package com.futuredyme.Dto.ScheduleBom;

import com.futuredyme.Dto.CycleSubspanGroupIndexDto;
import lombok.Getter;

import java.util.Arrays;

public class CycleData {

    @Getter
    private final CycleSubspanGroupIndexDto[] cycleSubspanGroupIndexDtos;

    public CycleData(CycleSubspanGroupIndexDto[] cycleSubspanGroupIndexDtos) {
        this.cycleSubspanGroupIndexDtos = Arrays.copyOf(cycleSubspanGroupIndexDtos, cycleSubspanGroupIndexDtos.length);
    }
}
