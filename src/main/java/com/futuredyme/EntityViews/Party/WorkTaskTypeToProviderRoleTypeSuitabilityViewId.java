package com.futuredyme.EntityViews.Party;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import org.hibernate.Hibernate;

import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class WorkTaskTypeToProviderRoleTypeSuitabilityViewId implements Serializable {
    private static final long serialVersionUID = 2319423105837146728L;
    @Column(name = "work_task_type_id")
    private Long workTaskTypeId;

    @Column(name = "party_id")
    private Long partyId;

    @Column(name = "provider_role_type_id")
    private Long providerRoleTypeId;

    public Long getWorkTaskTypeId() {
        return workTaskTypeId;
    }

    public Long getPartyId() {
        return partyId;
    }

    public Long getProviderRoleTypeId() {
        return providerRoleTypeId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        WorkTaskTypeToProviderRoleTypeSuitabilityViewId entity = (WorkTaskTypeToProviderRoleTypeSuitabilityViewId) o;
        return Objects.equals(this.workTaskTypeId, entity.workTaskTypeId) &&
                Objects.equals(this.providerRoleTypeId, entity.providerRoleTypeId) &&
                Objects.equals(this.partyId, entity.partyId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(workTaskTypeId, providerRoleTypeId, partyId);
    }

}