package com.futuredyme.ServiceLayers.Specifications;

import com.futuredyme.Data.Generic.Roles.Asset.AssetRoleWorkTaskSuitability;
import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskType;
import org.springframework.data.jpa.domain.Specification;

import java.util.Set;

import static com.futuredyme.ServiceLayers.Repositories.SpecificationUtils.createSpecification;
import static com.futuredyme.ServiceLayers.Repositories.SpecificationUtils.createSpecificationIn;

public class AssetRoleWorkTaskSuitabilitySpec {
    public static Specification<AssetRoleWorkTaskSuitability> hasWorkTaskTypeIdIn(Set<Long> idSet) {
        return createSpecificationIn((root -> root.get("workTaskType").get("id")), idSet);
    }
    public static Specification<AssetRoleWorkTaskSuitability> hasAssetIdIn(Set<Long> idSet) {
        return createSpecificationIn((root -> root.get("asset").get("id")), idSet);
    }
}
