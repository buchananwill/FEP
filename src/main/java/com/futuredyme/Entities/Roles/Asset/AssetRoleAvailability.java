package com.futuredyme.Entities.Roles.Asset;

import com.futuredyme.Dto.Generic.Tertiary.AssetRoleAvailabilityDto;
import com.futuredyme.Entities.Interfaces.IdSettable;
import com.futuredyme.Entities.Interfaces.IntersectionEntityRead;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Roles.AvailabilityCode;
import com.futuredyme.Entities.Roles.Party.Provider.RoleAvailability;
import com.futuredyme.Entities.Time.CycleSubspan;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

import java.util.function.Predicate;

@Entity
@Table(name = "asset_role_availability", uniqueConstraints = {
        @UniqueConstraint(name = "uc_asset_role_availability", columnNames = {"asset_id", "cycle_subspan_id"})
})
@Audited
public class AssetRoleAvailability implements
        SelfSerializing<AssetRoleAvailability, AssetRoleAvailabilityDto, Long>,
        LongIdentifiable, IdSettable<Long>,
        RoleAvailability<AssetRole>, IntersectionEntityRead<AssetRole, CycleSubspan> {
    @Getter
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @Getter
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "asset_role_id", nullable = false)
    private AssetRole assetRole;

    @Setter
    @Getter
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "asset_id", nullable = false)
    private Asset asset;

    @Getter
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "cycle_subspan_id", nullable = false)
    private CycleSubspan cycleSubspan;
    @Enumerated(EnumType.ORDINAL)
    private AvailabilityCode availabilityCode;

    /**
     * Hibernate ONLY
     * */
    protected AssetRoleAvailability() {
    }

    public static Predicate<AssetRoleAvailability> getAssetRoleTypePredicate(AssetRoleType assetRoleType) {
        return (assetRoleAvailability -> assetRoleAvailability.getAssetRole().getType().equals(assetRoleType));
    }

    public AssetRoleAvailability(AssetRole assetRole, CycleSubspan cycleSubspan, AvailabilityCode availabilityCode) {
        this.assetRole = assetRole;
        this.cycleSubspan = cycleSubspan;
        this.availabilityCode = availabilityCode;
        this.asset = assetRole.getAsset();
        this.asset.getAssetRoleAvailabilities().add(this);
        this.assetRole.getAssetRoleAvailabilities().add(this);

    }

    @Override
    public AvailabilityCode getAvailabilityCode() {
        return availabilityCode;
    }

    @Override
    public boolean setAvailabilityCode(AvailabilityCode availabilityCode) {

        if (this.availabilityCode != availabilityCode) {
            this.availabilityCode = availabilityCode;
            return true;
        }
        return false;
    }

    @Override
    public boolean isAvailable() {
        return availabilityCode.equals(AvailabilityCode.TRUE);
    }

    @Override
    public Long getRoleTypeId() {
        return getAssetRole().getType().getId();
    }


    @Override
    public AssetRole getEntityA() {
        return getAssetRole();
    }

    @Override
    public Long getCycleSubspanId() {
        return cycleSubspan.getId();
    }

    @Override
    public Long getBaseEntityId() {
        return asset.getId();
    }

    @Override
    public CycleSubspan getEntityB() {
        return getCycleSubspan();
    }

    @Override
    public AssetRoleAvailabilityDto convertToDto() {
        return AssetRoleAvailabilityDto.extract(this);
    }

    @Override
    public void setId(Long idValue) {
        this.id = idValue;
    }

    public boolean isNeverAvailable() {
        return getAvailabilityCode().equals(AvailabilityCode.NEVER);
    }
}
