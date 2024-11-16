package com.futuredyme.ServiceLayers.V2.Services;

import com.futuredyme.EntityViews.WorkSchemaNode.WorkTaskTypeViewId;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Immutable;

/**
 * Mapping for DB view
 */
@Getter
@Setter
@Entity
@Immutable
@Table(name = "resource_requirement_item_summary", schema = "org_example")
public class ResourceRequirementItemSummary {
    @Id
    @Column(name = "id")
    private Long id;

    @Embedded
    private WorkTaskTypeViewId workTaskTypeViewId;

    @Size(max = 255)
    @Column(name = "provider_role_type_name")
    private String providerRoleTypeName;

    @Size(max = 255)
    @Column(name = "asset_role_type_name")
    private String assetRoleTypeName;

}