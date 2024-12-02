package com.futuredyme.EntityViews.time;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.Getter;
import lombok.Setter;

import java.util.Objects;

@Embeddable
@Getter
@Setter
public class CycleSubspanGroupViewId {

    @Column(name = "cycle_subspan_group_id")
    private Long id;
    @Column(name = "join_ordinal")
    private Integer joinOrdinal;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CycleSubspanGroupViewId that)) return false;
        return Objects.equals(getId(), that.getId()) && Objects.equals(getJoinOrdinal(), that.getJoinOrdinal());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), getJoinOrdinal());
    }
}
