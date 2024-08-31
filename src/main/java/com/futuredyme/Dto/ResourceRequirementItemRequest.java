package com.futuredyme.Dto;

public record ResourceRequirementItemRequest(
        String providerRoleTypeName,
        String assetRoleTypeName,
        Integer requiredNumber
) {
}
