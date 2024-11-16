package com.futuredyme.EntityViews.time;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.Hibernate;

import java.io.Serializable;
import java.time.LocalTime;
import java.util.Objects;

@Getter
@Setter
@Embeddable
public class CycleSubspanDefinitionId implements Serializable {
    private static final long serialVersionUID = -5885360721784573771L;
    @Column(name = "start_time")
    private LocalTime startTime;

    @Column(name = "zero_indexed_cycle_day")
    private Integer zeroIndexedCycleDay;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        CycleSubspanDefinitionId entity = (CycleSubspanDefinitionId) o;
        return Objects.equals(this.startTime, entity.startTime) &&
                Objects.equals(this.zeroIndexedCycleDay, entity.zeroIndexedCycleDay);
    }

    @Override
    public int hashCode() {
        return Objects.hash(startTime, zeroIndexedCycleDay);
    }

}