package com.futuredyme.EntityViews.time;

import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanJoin;
import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

import java.time.LocalTime;

@Entity
@Immutable // Ensures that Hibernate treats the entity as read-only.
@Table(name = "cycle_subspan_group_view")
public class CycleSubspanGroupViewElement {

    @Id
    private Long id;

    @MapsId
    @JoinColumn(name = "cycle_subspan_join_id")
    @OneToOne
    private CycleSubspanJoin cycleSubspanJoin;

    @ManyToOne
    @JoinColumn(name = "cycle_subspan_id")
    private CycleSubspan cycleSubspan;

    @Column(name = "start_time")
    private LocalTime startTime;

    @Column(name = "end_time")
    private LocalTime endTime;

    @Column(name = "zero_indexed_cycle_day")
    private Integer zeroIndexedCycleDay;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cycle_subspan_group_id", insertable = false, updatable = false)
    private CycleSubspanGroupView cycleSubspanGroupView;

    @Column(name = "join_ordinal")
    private Integer joinOrdinal;

    public Long getId() {
        return id;
    }

    public CycleSubspan getCycleSubspan() {
        return cycleSubspan;
    }

    public CycleSubspanJoin getCycleSubspanJoin() {
        return cycleSubspanJoin;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public Integer getZeroIndexedCycleDay() {
        return zeroIndexedCycleDay;
    }

    public CycleSubspanGroupView getCycleSubspanGroupView() {
        return cycleSubspanGroupView;
    }

    public Integer getJoinOrdinal() {
        return joinOrdinal;
    }
}
