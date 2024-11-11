package com.futuredyme.Dto;

public record SuitabilitySummaryDto(
        String roleTypeName,
        String taskTypeName,
        String knowledgeLevelName,
        String knowledgeDomainName,
        Float rating
) implements com.futuredyme.Dto.Interfaces.HasWorkTaskTypeViewId {
}
