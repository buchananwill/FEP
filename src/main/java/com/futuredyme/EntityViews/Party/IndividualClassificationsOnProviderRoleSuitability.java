package com.futuredyme.EntityViews.Party;

import com.futuredyme.Utils.Maths;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Immutable;

import java.util.List;

/**
 * Mapping for DB view
 */
@Getter
@Setter
@Entity
@Immutable
@Table(name = "individual_classifications_on_provider_role_suitability")
public class IndividualClassificationsOnProviderRoleSuitability implements ResourceRequirementItemWithoutIndex {
    @Id
    @Column(name = "resource_requirement_item_id")
    private Long resourceRequirementItemId;

    @Column(name = "work_task_type_id")
    private Long workTaskTypeId;



    @Column(name = "provider_role_type_id")
    private Long providerRoleTypeId;

    @Column(name = "party_subset", length = Integer.MAX_VALUE)
    private String partySubset;

    @Override
    public Long getId() {
        return resourceRequirementItemId;
    }


    @Override
    public List<Long> getBaseEntitySubsetIdList() {
        return Maths.getLongList(partySubset);
    }

    @Override
    public Long getResourceRequirementItemId() {
        return resourceRequirementItemId;
    }


    @Override
    public Long getWorkTaskTypeId() {
        return workTaskTypeId;
    }


    @Override
    public Long getResourceRoleTypeId() {
        return providerRoleTypeId;
    }
}