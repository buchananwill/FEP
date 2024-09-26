package com.futuredyme.EntityViews.time;

import com.futuredyme.Entities.Time.CycleSubspanGroup;
import jakarta.persistence.*;
import org.hibernate.annotations.Immutable;

import java.time.LocalTime;
import java.util.List;

@Entity
@Immutable // Read-only entity
@Table(name = "cycle_subspan_group_view")
public class CycleSubspanGroupView {

    @Id
    @Column(name = "cycle_subspan_group_id")
    private Long id;

    @MapsId
    @OneToOne
    @JoinColumn(name = "cycle_subspan_group_id")
    private CycleSubspanGroup cycleSubspanGroup;

    @Column(name = "csg_start_time")
    private LocalTime csgStartTime;

    @Column(name = "csg_end_time")
    private LocalTime csgEndTime;

    @Column(name = "size")
    private Integer size;

    @OneToMany(mappedBy = "cycleSubspanGroupView", fetch = FetchType.LAZY)
    private List<CycleSubspanGroupViewElement> cycleSubspanElements;

    public Long getId() {
        return id;
    }

    public CycleSubspanGroup getCycleSubspanGroup() {
        return cycleSubspanGroup;
    }

    public LocalTime getCsgStartTime() {
        return csgStartTime;
    }

    public LocalTime getCsgEndTime() {
        return csgEndTime;
    }

    public Integer getSize() {
        return size;
    }

    public List<CycleSubspanGroupViewElement> getCycleSubspanElements() {
        return cycleSubspanElements;
    }


}
