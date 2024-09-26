package com.futuredyme.Dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.futuredyme.Dto.Generic.Primary.KnowledgeLevelSeriesDto;
import com.futuredyme.Dto.Generic.Secondary.KnowledgeDomainDto;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import org.javatozod.GenerateZodSchema;

import java.util.List;

@GenerateZodSchema
public record WorkTaskTypeListMatrix(
        @Size(min = 1, message = ValidationErrorMessages.PLEASE_SUPPLY_AT_LEAST_ONE + "knowledgeLevelSeries")
        List<KnowledgeLevelSeriesDto> knowledgeLevelSeriesDtoList,
        @Size(min = 1, message = ValidationErrorMessages.PLEASE_SUPPLY_AT_LEAST_ONE + "knowledgeDomain")
        List<KnowledgeDomainDto> knowledgeDomainDtoList,
        @Size(min = 1, message = ValidationErrorMessages.PLEASE_SUPPLY_AT_LEAST_ONE + "workTaskTypeName")
        List<String> workTaskTypeNames
) {

    @JsonIgnore
    public WorkTaskTypeMatrix getSetMatrix() {
        return new WorkTaskTypeMatrix(knowledgeLevelSeriesDtoList, knowledgeDomainDtoList, workTaskTypeNames);
    }

}
