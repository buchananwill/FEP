package com.futuredyme.Dto;

import com.futuredyme.Entities.Roles.Asset.AssetRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import jakarta.persistence.criteria.CriteriaBuilder;

public record ResourceRequirementItemRequest(
        ProviderRoleType providerRoleType,
        AssetRoleType assetRoleType,
        Integer requiredNumber
) {
}
