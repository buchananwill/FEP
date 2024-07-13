package com.futuredyme.Dto.DataSummaries;

import com.futuredyme.Dto.Generic.Tertiary.CycleSubspanDto;
import com.futuredyme.Dto.Generic.WorkProjectSeriesAssignmentDto;
import org.javatozod.GenerateZodSchema;

import java.util.List;
import java.util.Map;

@GenerateZodSchema
public record WorkProjectSeriesAssignmentTableDto(
        List<CycleSubspanDto> cycleSubspanDtoList,
        Map<Long, Map<Long, List<Long>>> organizationToCycleSubspanIdToAssignmentId,
        Map<Long, WorkProjectSeriesAssignmentDto> assignmentIdToDtoMap
) {
}
