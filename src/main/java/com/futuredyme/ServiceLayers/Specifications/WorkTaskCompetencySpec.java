package com.futuredyme.ServiceLayers.Specifications;

import com.futuredyme.Data.Generic.Roles.Asset.AssetRoleWorkTaskSuitability;
import com.futuredyme.Data.Generic.Roles.Party.WorkTaskCompetency;
import org.springframework.data.jpa.domain.Specification;

import java.util.Set;

import static com.futuredyme.ServiceLayers.Repositories.SpecificationUtils.createSpecificationIn;

public class WorkTaskCompetencySpec {
    public static Specification<WorkTaskCompetency> hasWorkTaskTypeIdIn(Set<Long> idSet) {
        return createSpecificationIn((root -> root.get("workTaskType").get("id")), idSet);
    }
    public static Specification<WorkTaskCompetency> hasProviderRoleIdIn(Set<Long> idSet) {
        return createSpecificationIn((root -> root.get("providerRole").get("id")), idSet);
    }
}
