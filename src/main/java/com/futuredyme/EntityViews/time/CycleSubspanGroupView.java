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
import java.util.Objects;


@Entity
@Immutable // Read-only entity
@Table(name = "cycle_subspan_group_view")
public class CycleSubspanGroupView implements SelfSerializing<CycleSubspanGroupView, CycleSubspanGroupViewDto, Long> {

    @Id
    @EmbeddedId
    private CycleSubspanGroupViewId id;
    @Getter
    @Column(name = "group_start_time")
    private LocalTime groupStartTime;
    @Getter
    @Column(name = "group_end_time")
    private LocalTime groupEndTime;
    @Getter
    @Column(name = "size")
    private Integer size;
    @Getter
    @ManyToOne
    @JoinColumn(name = "cycle_id")
    private Cycle cycle;

    @Getter
    @Column(name = "zero_indexed_cycle_day")
    private Integer zeroIndexedCycleDay;

    @Override
    public int hashCode() {
        return Objects.hash(getId());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CycleSubspanGroupView that)) return false;
        return Objects.equals(getId(), that.getId());
    }

    public void setCycle(Cycle cycle) {
        this.cycle = cycle;
    }

    public CycleSubspanGroupViewId getEmbeddedId() {
        return id;
    }

    public void setEmbeddedId(CycleSubspanGroupViewId id) {
        this.id = id;
    }

    public Long getId() {
        return id.getId();
    }

    public Integer getJoinOrdinal() {
        return id.getJoinOrdinal();
    }

    @Override
    public CycleSubspanGroupViewDto convertToDto() {
        return CycleSubspanGroupViewDto.extract(this);
    }
}
