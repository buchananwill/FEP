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
public class RelevantProviderRoleSuitabilityId implements Serializable {
    private static final long serialVersionUID = -6871153266567951341L;
    @Column(name = "resource_requirement_item_id")
    private Long resourceRequirementItemId;

    @Column(name = "party_id")
    private Long partyId;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        RelevantProviderRoleSuitabilityId entity = (RelevantProviderRoleSuitabilityId) o;
        return Objects.equals(this.partyId, entity.partyId) &&
                Objects.equals(this.resourceRequirementItemId, entity.resourceRequirementItemId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(partyId, resourceRequirementItemId);
    }

}