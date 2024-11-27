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
@Table(name = "cycle_subspan_group_index", schema = "org_some_data")
public class CycleSubspanGroupIndex {
    @Id
    @Column(name = "cycle_subspan_group_id")
    private Long cycleSubspanGroupId;

    @Column(name = "cycle_subspan_index_list", length = Integer.MAX_VALUE)
    private String cycleSubspanIndexList;

    @Column(name = "cycle_subspan_group_index")
    private Integer cycleSubspanGroupIndex;

    @Column(name = "cycle_id")
    private Long cycleId;

    // TODO make this int
    @Column(name = "size")
    private Integer size;

    @Column(name = "zero_indexed_cycle_day")
    private Integer zeroIndexedCycleDay;

    @Column(name = "subset_id_list", length = Integer.MAX_VALUE)
    private String subsetIdList;

}