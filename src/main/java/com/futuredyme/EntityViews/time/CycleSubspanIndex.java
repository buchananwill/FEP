package com.futuredyme.EntityViews.time;

import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.ServiceLayers.Config.MapperProvider;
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
@Table(name = "cycle_subspan_index")
public class CycleSubspanIndex implements SelfSerializing<CycleSubspanIndex, CycleSubspanIndexDto, Long> {
    @Id
    @Column(name = "id")
    private Long id;

    @Column(name = "cycle_subspan_index")
    private Integer cycleSubspanIndex;

    @Column(name = "cycle_id")
    private Long cycleId;

    @Override
    public CycleSubspanIndexDto convertToDto() {
        return MapperProvider.getMapper(CycleSubspanIndexMapper.class).toDto(this);
    }
}