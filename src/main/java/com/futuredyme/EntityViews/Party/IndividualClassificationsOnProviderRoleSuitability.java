package com.futuredyme.EntityViews.Party;

import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.EntityViews.ResourceRequirementItemWithClassification;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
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
@Table(name = "individual_classifications_on_provider_role_suitability")
public class IndividualClassificationsOnProviderRoleSuitability implements LongIdentifiable, ResourceRequirementItemWithClassification<ProviderRole> {
    @Id
    @Column(name = "resource_requirement_item_id")
    private Long resourceRequirementItemId;

    @Column(name = "work_task_type_id")
    private Long workTaskTypeId;

    @Formula("""
            (SELECT wttai.work_task_type_index FROM work_task_type_area_index wttai
            where wttai.id = work_task_type_id)
            """)
    private Integer workTaskTypeIndex;


    @Column(name = "provider_role_type_id")
    private Long providerRoleTypeId;

    @Column(name = "party_subset", length = Integer.MAX_VALUE)
    private String partySubset;

    @Column(name = "classification_set_id")
    private Long classificationSetId;

    @Column(name = "available_party_count")
    private Long availablePartyCount;

    @Override
    public Long getId() {
        return resourceRequirementItemId;
    }

    @Override
    public Long getClassificationSetId() {
        return classificationSetId;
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