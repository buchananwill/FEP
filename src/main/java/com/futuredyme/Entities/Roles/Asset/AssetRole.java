package com.futuredyme.Entities.Roles.Asset;

import com.futuredyme.Dto.Generic.Secondary.AssetRoleDto;
import com.futuredyme.Dto.Generic.Types.AssetRoleTypeDto;
import com.futuredyme.Entities.Interfaces.EntityWithType;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Physical.Asset.Asset;
import com.futuredyme.Entities.Scheduling.Work.Tasks.WorkTaskUtilization;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.*;

@Entity
@Table(name = "asset_role")
@Audited
public class AssetRole implements SelfSerializing<AssetRole, AssetRoleDto, Long>, EntityWithType<AssetRole, AssetRoleType, AssetRoleTypeDto> {

    @ManyToOne
    private Asset asset; // The asset associated with this role.
    private String name; // Useful if this asset performs this role intermittently, and the distinct eras need separate records.
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private AssetRoleType assetRoleType;
    @Id
    @GeneratedValue
    private Long id;

    @OneToMany(mappedBy = "assetRole", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WorkTaskUtilization> workTaskUtilizations = new ArrayList<>();

    public List<WorkTaskUtilization> getWorkTaskUtilizations() {
        return workTaskUtilizations;
    }

    public AssetRole(Asset asset, String name, AssetRoleType assetRoleType) {
        this.asset = asset;
        this.name = name;
        this.assetRoleType = assetRoleType;
    }

    public AssetRole() {
    }

    public Asset getAsset() {
        return asset;
    }

    public void setAsset(Asset asset) {
        this.asset = asset;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public AssetRoleType getAssetRoleType() {
        return assetRoleType;
    }

    public void setAssetRoleType(AssetRoleType assetRoleType) {
        this.assetRoleType = assetRoleType;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AssetRole assetRole)) return false;
        return Objects.equals(id, assetRole.getId());
    }

    @Override
    public AssetRoleType getType() {
        return getAssetRoleType();
    }

    @Override
    public void setType(AssetRoleType type) {
        setAssetRoleType(type);
    }

    @Override
    public AssetRoleDto convertToDto() {
        return AssetRoleDto.extract(this);
    }
}
