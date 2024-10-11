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
public class OrganizationLeafTotalAllocationFeasibilityId implements Serializable {
    private static final long serialVersionUID = 6949812341020781392L;
    @Column(name = "organization_id")
    private Long organizationId;

    @Column(name = "cycle_id")
    private Long cycleId;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        OrganizationLeafTotalAllocationFeasibilityId entity = (OrganizationLeafTotalAllocationFeasibilityId) o;
        return Objects.equals(this.organizationId, entity.organizationId) &&
                Objects.equals(this.cycleId, entity.cycleId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(organizationId, cycleId);
    }

}