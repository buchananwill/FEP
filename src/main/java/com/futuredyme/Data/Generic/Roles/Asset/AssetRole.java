package com.futuredyme.Data.Generic.Roles.Asset;

import com.futuredyme.Data.Generic.Physical.Asset.Asset;
import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskUtilization;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "asset_role")
@Audited
public class AssetRole {

    @ManyToOne
    private Asset asset; // The assets associated with this role.
    private String name; // The role this asset is playing.
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private AssetRoleType assetRoleType;
    @Id
    @GeneratedValue
    private Long id;

    @OneToMany(mappedBy = "assetRole", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<WorkTaskUtilization> workTaskUtilizations = new LinkedHashSet<>();

    public Set<WorkTaskUtilization> getWorkTaskUtilizations() {
        return workTaskUtilizations;
    }

    public void setWorkTaskUtilizations(Set<WorkTaskUtilization> workTaskUtilizations) {
        this.workTaskUtilizations = workTaskUtilizations;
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

}
