package com.futuredyme.EntityViews.Party;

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
public class OrganizationLeafCycleSubspanGroupFeasibilityId implements Serializable {
    private static final long serialVersionUID = 4777958008675095640L;
    @Column(name = "organization_id")
    private Long organizationId;

    @Column(name = "cycle_id")
    private Long cycleId;

    @Column(name = "rank_size")
    private Integer rankSize;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        OrganizationLeafCycleSubspanGroupFeasibilityId entity = (OrganizationLeafCycleSubspanGroupFeasibilityId) o;
        return Objects.equals(this.organizationId, entity.organizationId) &&
                Objects.equals(this.cycleId, entity.cycleId) &&
                Objects.equals(this.rankSize, entity.rankSize);
    }

    @Override
    public int hashCode() {
        return Objects.hash(organizationId, cycleId, rankSize);
    }

}