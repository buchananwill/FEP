package com.futuredyme.Data.Generic.Scheduling.Models;

import com.futuredyme.Data.Generic.Scheduling.EntityGraphNames;
import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

@NamedEntityGraph(
        name = EntityGraphNames.CYCLE_SUBSPAN_JOINS_GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "cycleSubspanGroup"),
                @NamedAttributeNode(value = "cycleSubspan")
        }

)
@Entity
public class CycleSubspanJoin implements Comparable<CycleSubspanJoin>{

    @Id
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    private CycleSubspan cycleSubspan;
    @Id
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    private CycleSubspanGroup cycleSubspanGroup;

    protected CycleSubspanJoin() {
    }

    public CycleSubspanJoin(CycleSubspan cycleSubspan, CycleSubspanGroup cycleSubspanGroup) {
        this.cycleSubspan = cycleSubspan;
        this.cycleSubspanGroup = cycleSubspanGroup;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CycleSubspanJoin that)) return false;
        return Objects.equals(cycleSubspan, that.getCycleSubspan()) && Objects.equals(cycleSubspanGroup, that.getCycleSubspanGroup());
    }

    @Override
    public int hashCode() {
        return Objects.hash(cycleSubspan, cycleSubspanGroup);
    }

    public CycleSubspan getCycleSubspan() {
        return cycleSubspan;
    }


    public CycleSubspanGroup getCycleSubspanGroup() {
        return cycleSubspanGroup;
    }

    @Override
    public int compareTo(@NotNull CycleSubspanJoin o) {
        if (o.equals(this)) return 0;
        if (o.getCycleSubspanGroup().equals(this.cycleSubspanGroup)) return o.getCycleSubspan().compareTo(this.cycleSubspan);
        else return (o.getCycleSubspanGroup().compareTo(this.cycleSubspanGroup));
    }
}
