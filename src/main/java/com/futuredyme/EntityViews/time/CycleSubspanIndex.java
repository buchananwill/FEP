package com.futuredyme.EntityViews.time;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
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
@Table(name = "cycle_subspan_index", schema = "org_example")
public class CycleSubspanIndex {
    @Id
    @Column(name = "id")
    private Long id;

    @Column(name = "cycle_subspan_index")
    private Integer cycleSubspanIndex;

    @Column(name = "cycle_id")
    private Long cycleId;

}