package com.futuredyme.Generic.MetaData.Types;

import com.futuredyme.Generic.Data.Roles.AssetRole;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "asset_role_type")
public class AssetRoleType {


    @Column(unique = true)
    String name = "";
    @OneToMany(mappedBy = "assetRoleType", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    Set<AssetRole> assetRoleTypeInstances = new HashSet<>();
    @Id
    @GeneratedValue
    private Long id;

    public AssetRoleType() {
    }

    public AssetRoleType(String name) {
        this.name = name;
    }

    public Set<AssetRole> getAssetRolesOfType() {
        return assetRoleTypeInstances;
    }

    public void setAssetRolesOfType(Set<AssetRole> assetRolesOfTypeInstance) {
        this.assetRoleTypeInstances = assetRolesOfTypeInstance;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;

    }

    @PrePersist
    public void setGenericName() {
        if (name.isEmpty()) name = "unnamed role type";
    }

    @Override
    public int hashCode() {
        if (id != null)
            return Objects.hash(id);
        else return Objects.hash(name);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AssetRoleType that)) return false;
        if (id != null && that.getId() != null)
            return Objects.equals(id, that.getId());
        else return Objects.equals(name, that.getName());
    }

    @Override
    public String toString() {
        return "AssetRoleType{" +
                "'" + name + '\'' +
                '}';
    }
    
}
