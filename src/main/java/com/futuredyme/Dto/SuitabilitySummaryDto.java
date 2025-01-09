package com.futuredyme.Dto;

import com.futuredyme.Dto.Interfaces.HasWorkTypeViewId;

public record SuitabilitySummaryDto(
        String roleTypeName,
        String workTypeCategory,
        String knowledgeLevelName,
        String knowledgeDomainName,
        Float rating
) implements HasWorkTypeViewId {
}
