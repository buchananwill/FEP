package com.futuredyme.ServiceLayers.Utils.Specifications;

import com.futuredyme.Entities.Roles.Asset.AssetRoleTypeWorkTaskTypeSuitability;
import org.springframework.data.jpa.domain.Specification;

import java.util.Set;

import static com.futuredyme.ServiceLayers.Repositories.SpecificationUtils.createSpecificationIn;

public class AssetRoleWorkTaskSuitabilitySpec {
    public static Specification<AssetRoleTypeWorkTaskTypeSuitability> hasWorkTaskTypeIdIn(Set<Long> idSet) {
        return createSpecificationIn((root -> root.get("workTaskType").get("id")), idSet);
    }
    public static Specification<AssetRoleTypeWorkTaskTypeSuitability> hasAssetIdIn(Set<Long> idSet) {
        return createSpecificationIn((root -> root.get("asset").get("id")), idSet);
    }
}
