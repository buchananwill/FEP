package com.futuredyme.EntityViews.time;

import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Time.Cycle;
import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

import java.time.LocalTime;
import java.util.Objects;

@Entity
@Immutable // Ensures that Hibernate treats the entity as read-only.
@Table(name = "cycle_subspan_group_view")
public class CycleSubspanJoinView implements SelfSerializing<CycleSubspanJoinView, CycleSubspanGroupViewElementDto, Long> {

    @Id
    @Column(name = "cycle_subspan_join_id")
    private Long id;

    @JoinColumn(name = "cycle_subspan_id")
    private Long cycleSubspanId;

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
    @ManyToOne
    @JoinColumn(name = "cycle_id")
    private Cycle cycle;

    public Long getCycleSubspanId() {
        return cycleSubspanId;
    }

    public Cycle getCycle() {
        return cycle;
    }


    public Long getId() {
        return id;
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

    @Override
    public CycleSubspanGroupViewElementDto convertToDto() {
        return CycleSubspanGroupViewElementDto.extract(this);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CycleSubspanJoinView that)) return false;
        return Objects.equals(getId(), that.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(getId());
    }
}
