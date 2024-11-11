package com.futuredyme.EntityViews.Party;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Immutable;

import java.math.BigDecimal;

/**
 * Mapping for DB view
 */
@Getter
@Setter
@Entity
@Immutable
@Table(name = "organization_leaf_cycle_subspan_group_feasibility")
public class OrganizationLeafCycleSubspanGroupFeasibility {
    @EmbeddedId
    private OrganizationLeafCycleSubspanGroupFeasibilityId id;


    @Column(name = "rank_size_inherited_allocation")
    private Integer rankSizeInheritedAllocation;

    @Column(name = "residual_cycle_subspan_groups_per_size")
    private Integer residualCycleSubspanGroupsPerSize;

}