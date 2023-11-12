package com.futuredyme.Data.Generic.Scheduling.Models;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

@Entity
public class CycleSubspanJoin implements Comparable<CycleSubspanJoin>{

    @Id
    @ManyToOne
    private CycleSubspan cycleSubspan;
    @Id
    @ManyToOne
    private CycleSubspanGroup group;

    public CycleSubspanJoin() {
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CycleSubspanJoin that)) return false;
        return Objects.equals(cycleSubspan, that.cycleSubspan) && Objects.equals(group, that.group);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cycleSubspan, group);
    }

    public CycleSubspan getCycleSubspan() {
        return cycleSubspan;
    }


    public CycleSubspanGroup getGroup() {
        return group;
    }

    @Override
    public int compareTo(@NotNull CycleSubspanJoin o) {
        if (o.equals(this)) return 0;
        if (o.group.equals(this.group)) return o.cycleSubspan.compareTo(this.cycleSubspan);
        else return (o.group.compareTo(this.group));
    }
}
