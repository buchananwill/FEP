package com.futuredyme.Dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.futuredyme.Dto.Generic.Primary.KnowledgeLevelSeriesDto;
import com.futuredyme.Dto.Generic.Secondary.KnowledgeDomainDto;

import java.util.List;

public record WorkTaskTypeListMatrix(
        List<KnowledgeLevelSeriesDto> knowledgeLevelSeriesDtoList,
        List<KnowledgeDomainDto> knowledgeDomainDtoList,
        List<String> workTaskTypeNames
) {

    @JsonIgnore
    public WorkTaskTypeMatrix getSetMatrix() {
        return new WorkTaskTypeMatrix(knowledgeLevelSeriesDtoList, knowledgeDomainDtoList, workTaskTypeNames);
    }

}
