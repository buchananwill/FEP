package com.futuredyme.EntityViews.time;

import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Time.Cycle;
import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.annotations.Immutable;

import java.time.LocalTime;
import java.util.List;

@Getter
@Entity
@Immutable // Read-only entity
@Table(name = "cycle_subspan_group_view")
public class CycleSubspanGroupView implements SelfSerializing<CycleSubspanGroupView, CycleSubspanGroupViewDto, Long> {

    @Id
    @Column(name = "cycle_subspan_group_id")
    private Long id;

    @Column(name = "group_start_time")
    private LocalTime groupStartTime;

    @Column(name = "group_end_time")
    private LocalTime groupEndTime;

    @Column(name = "size")
    private Integer size;

    @ManyToOne
    @JoinColumn(name = "cycle_id")
    private Cycle cycle;

    @OneToMany(mappedBy = "cycleSubspanGroupView", fetch = FetchType.EAGER)
    @Fetch(FetchMode.SUBSELECT)
    private List<CycleSubspanJoinView> cycleSubspanElements;

    @Column(name = "zero_indexed_cycle_day")
    private Integer zeroIndexedCycleDay;

    public void setCycle(Cycle cycle) {
        this.cycle = cycle;
    }


    @Override
    public CycleSubspanGroupViewDto convertToDto() {
        return CycleSubspanGroupViewDto.extract(this);
    }
}
