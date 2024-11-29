package com.futuredyme.Dto.ScheduleBom;

import com.futuredyme.Dto.CycleSubspanGroupIndexDto;

import java.lang.reflect.Array;
import java.util.Arrays;

public class CycleData {

    private final CycleSubspanGroupIndexDto[] cycleSubspanGroupIndexDtos;

    public CycleData(CycleSubspanGroupIndexDto[] cycleSubspanGroupIndexDtos) {
        this.cycleSubspanGroupIndexDtos = Arrays.copyOf(cycleSubspanGroupIndexDtos, cycleSubspanGroupIndexDtos.length);
    }
}
