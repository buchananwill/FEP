package com.futuredyme.EntityViews.Party;

import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.EntityViews.ResourceRoleSuitability;
import com.futuredyme.EntityViews.ResourceRoleSuitabilityWithoutIndex;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Formula;
import org.hibernate.annotations.Immutable;

/**
 * Mapping for DB view
 */
@Getter
@Setter
@Entity
@Immutable
@Table(name = "relevant_provider_role_suitabilities")
public class RelevantProviderRoleSuitability implements ResourceRoleSuitabilityWithoutIndex<ProviderRole> {
    @EmbeddedId
    private RelevantProviderRoleSuitabilityId id;

    public Long getPartyId() {
        return getId().getPartyId();
    }

    @Column(name = "work_task_type_id")
    private Long workTaskTypeId;

    @Column(name = "provider_role_type_id")
    private Long providerRoleTypeId;


    public Long getResourceRequirementItemId() {
        return getId().getResourceRequirementItemId();
    }


    public Long getBaseResourceId() {
        return getPartyId();
    }


    public Long getRoleTypeId() {
        return getProviderRoleTypeId();
    }
}