package com.futuredyme.EntityViews.WorkSchemaNode;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.annotations.Immutable;

import java.math.BigDecimal;
import java.util.Collection;

/**
 * Mapping for DB view
 */
@Getter
@Setter
@Entity
@Immutable
@Table(name = "work_schema_node_root_total_delivery_allocation_rollup")
public class WorkSchemaNodeRootTotalDeliveryAllocationRollup {
    @Id
    @Column(name = "id")
    private Long id;

    @Size(max = 50)
    @Column(name = "name", length = 50)
    private String name;

    @Column(name = "delivery_allocation_sum")
    private Long deliveryAllocationSum;


    @Setter
    @Getter
    @OneToMany(mappedBy = "root", fetch = FetchType.EAGER)
    @Fetch(FetchMode.SUBSELECT)
    private Collection<WorkSchemaNodeLeaf> workSchemaNodeLeaf;

}