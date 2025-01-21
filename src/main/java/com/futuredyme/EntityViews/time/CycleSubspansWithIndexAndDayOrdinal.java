package com.futuredyme.EntityViews.time;

import com.futuredyme.Dto.CycleSubspansWithIndexAndDayOrdinalDto;
import com.futuredyme.Dto.mapping.CycleSubspansWithIndexAndDayOrdinalMapper;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.ServiceLayers.Config.MapperProvider;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;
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
@Table(name = "cycle_subspans_with_index_and_day_ordinal", schema = "org_some_data")
public class CycleSubspansWithIndexAndDayOrdinal implements SelfSerializing<CycleSubspansWithIndexAndDayOrdinal, CycleSubspansWithIndexAndDayOrdinalDto, Long> {
    @Id
    @Column(name = "id")
    private Long id;

    @Column(name = "cycle_id")
    private Long cycleId;

    @Column(name = "zero_indexed_cycle_day")
    private Integer zeroIndexedCycleDay;

    @Column(name = "start_time")
    private LocalTime startTime;

    @Column(name = "end_time")
    private LocalTime endTime;

    @Size(max = 255)
    @Column(name = "name")
    private String name;

    @Column(name = "cycle_day_zero")
    private Short cycleDayZero;

    @Column(name = "day_ordinal")
    private Long dayOrdinal;

    @Column(name = "cycle_subspan_index")
    private Long cycleSubspanIndex;

    @Override
    public CycleSubspansWithIndexAndDayOrdinalDto convertToDto() {
        return MapperProvider.getMapper(CycleSubspansWithIndexAndDayOrdinalMapper.class).toDto(this);
    }
}