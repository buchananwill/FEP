package com.futuredyme.EntityViews.time;

import com.futuredyme.Dto.Time.SpecialRead.CycleSubspanGroupIndexDto;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.ServiceLayers.Config.MapperProvider;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Immutable;

import java.time.LocalTime;

/**
 * Mapping for DB view
 */
@Getter
@Setter
@Entity
@Immutable
@Table(name = "cycle_subspan_group_index")
public class CycleSubspanGroupIndex implements SelfSerializing<CycleSubspanGroupIndex, CycleSubspanGroupIndexDto, Long> {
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

    @Column(name = "group_start_time")
    private LocalTime groupStartTime;

    @Column(name = "group_end_time")
    private LocalTime groupEndTime;

    @Override
    public CycleSubspanGroupIndexDto convertToDto() {
        return MapperProvider.getMapper(CycleSubspanGroupIndexMapper.class).toDto(this);
    }

    @Override
    public Long getId() {
        return cycleSubspanGroupId;
    }
}