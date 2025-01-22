package com.futuredyme.EntityViews;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.Hibernate;

import java.io.Serializable;
import java.util.Objects;

@Getter
@Setter
@Embeddable
public class WorkTaskCycleSubspanAssignmentId implements Serializable {
    private static final long serialVersionUID = -9111007747224768333L;
    @Column(name = "id")
    private Long id;

    @Column(name = "cycle_subspan_id")
    private Long cycleSubspanId;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        WorkTaskCycleSubspanAssignmentId entity = (WorkTaskCycleSubspanAssignmentId) o;
        return Objects.equals(this.cycleSubspanId, entity.cycleSubspanId) &&
                Objects.equals(this.id, entity.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cycleSubspanId, id);
    }

}