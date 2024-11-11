package com.futuredyme.EntityViews.Asset;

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
public class RelevantAssetRoleSuitabilityId implements Serializable {
    private static final long serialVersionUID = -3594545497989607718L;
    @Column(name = "resource_requirement_item_id")
    private Long resourceRequirementItemId;

    @Column(name = "asset_id")
    private Long assetId;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) return false;
        RelevantAssetRoleSuitabilityId entity = (RelevantAssetRoleSuitabilityId) o;
        return Objects.equals(this.assetId, entity.assetId) &&
                Objects.equals(this.resourceRequirementItemId, entity.resourceRequirementItemId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(assetId, resourceRequirementItemId);
    }

}