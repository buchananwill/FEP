package com.futuredyme.Dto.Time.Creation;

import jakarta.validation.constraints.Size;

import java.io.Serializable;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;

/**
 * DTO for {@link com.futuredyme.EntityViews.time.CycleSubspanDefinition}
 */
public record CycleSubspanDefinitionDto(LocalTime startTime, Integer zeroIndexedCycleDay, LocalTime endTime,
                                        String beginsGroupsOfSize,
                                        @Size(max = 255) String name) implements Serializable {
    public List<Integer> getBeginsGroupsOfSizeIntList() {
        return Arrays.stream(beginsGroupsOfSize.split(",")).filter(str -> !str.isEmpty() && !str.isBlank()).map(Integer::parseInt).toList();
    }
}