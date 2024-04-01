package com.futuredyme.ServiceLayers.Specifications;

import com.futuredyme.Data.Generic.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Data.Generic.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import org.springframework.data.jpa.domain.Specification;

import java.util.Set;

import static com.futuredyme.ServiceLayers.Repositories.SpecificationUtils.createSpecification;
import static com.futuredyme.ServiceLayers.Repositories.SpecificationUtils.createSpecificationIn;

public class WorkTaskCompetencySpec {
    public static Specification<ProviderRoleTypeWorkTaskTypeSuitability> hasWorkTaskTypeIdIn(Set<Long> idSet) {
        return createSpecificationIn((root -> root.get("workTaskType").get("id")), idSet);
    }
    public static Specification<ProviderRoleTypeWorkTaskTypeSuitability> hasPartyIdIn(Set<Long> idSet) {
        return createSpecificationIn((root -> root.get("party").get("id")), idSet);
    }

    public static Specification<ProviderRoleTypeWorkTaskTypeSuitability> hasProviderRoleTypeId(Long providerRoleTypeId) {
        return createSpecification((root -> root.get("providerRoleType").get("id")), providerRoleTypeId);
    }
}
