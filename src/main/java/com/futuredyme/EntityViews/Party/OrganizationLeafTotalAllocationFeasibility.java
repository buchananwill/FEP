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
@Table(name = "organization_leaf_total_allocation_feasibility")
public class OrganizationLeafTotalAllocationFeasibility {
    @EmbeddedId
    private OrganizationLeafTotalAllocationFeasibilityId id;

    @Column(name = "total_allocation_all_sizes")
    private Integer totalAllocationAllSizes;

    @Column(name = "residual_cycle_subspan_count")
    private Integer residualCycleSubspanCount;

}