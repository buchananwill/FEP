package com.futuredyme.Data.Generic.Physical.Asset;

import com.futuredyme.Data.Generic.Interfaces.SelfSerializing;
import com.futuredyme.Data.Generic.Party.Party;
import com.futuredyme.Data.Generic.MetaData.Relationships.*;
import com.futuredyme.Data.Generic.Physical.Product.Product;
import com.futuredyme.Data.Generic.Roles.Asset.AssetRole;
import com.futuredyme.Data.Generic.Roles.Asset.AssetRoleWorkTaskSuitability;
import com.futuredyme.ServiceLayers.Dto.Generic.AssetDto;
import jakarta.persistence.*;
import org.hibernate.annotations.NaturalId;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;
import org.jetbrains.annotations.NotNull;

import java.util.*;

/**
 * <strong>Asset</strong> maps to a specific unique instance of a physical thing.<br>
 * Assets can be part of other assets, but cannot be part of multiple assets simultaneously.<br>
 * The hierarchies are mapped via {@link AssetClosure}.<br>
 * Assets may have a natural ID of an assetCode, e.g. a car chassis ID.
 * */
@Entity
@Table(name = "asset")
@Inheritance(strategy = InheritanceType.JOINED)
@Audited
public class Asset implements ClosureNode<Asset, AssetClosure>, SelfSerializing<Asset, AssetDto> {

    @Transient
    ClosureManager<Asset, AssetClosure> closureManager = new ClosureManager<>(this);
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "product_archetype_id")
    @NotAudited
    private Product productArchetype;
    @Id
    @GeneratedValue
    private Long id;
    @Column(name = "asset_code", unique = true)
    @NaturalId
    private String assetCode;
    private String name;
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "asset_type_id")
    private AssetType assetType;
    @ManyToOne()
    @JoinColumn(name = "owner_id")
    private Party owner;
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth ASC")
    private List<AssetClosure> closuresAsParent = new ArrayList<>();
    @OneToMany(mappedBy = "child", cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @OrderBy("depth ASC")
    private List<AssetClosure> closuresAsChild = new ArrayList<>();
    @OneToMany(mappedBy = "asset", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<AssetComponent> assetComponents = new LinkedHashSet<>();

    @OneToMany(mappedBy = "asset", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AssetRoleWorkTaskSuitability> assetRoleWorkTaskSuitabilities = new ArrayList<>();
    @OneToMany(mappedBy = "asset")
    private Collection<AssetRole> assetRoles = new ArrayList<>();

    protected Asset() {
    }

    public Asset(String name) {
        this.name = name;
        closureManager.addRecursiveRelationship();
    }

    public Asset(String name, AssetType assetType, Party owner) {
        this.name = name;
        this.assetType = assetType;
        this.owner = owner;
        closureManager.addRecursiveRelationship();
        this.assetType.getAssets().add(this);
    }

    public List<AssetRoleWorkTaskSuitability> getAssetRoleWorkTaskSuitabilities() {
        return assetRoleWorkTaskSuitabilities;
    }

    public void setAssetRoleWorkTaskSuitabilities(List<AssetRoleWorkTaskSuitability> assetRoleWorkTaskSuitabilities) {
        this.assetRoleWorkTaskSuitabilities = assetRoleWorkTaskSuitabilities;
    }

    public Set<AssetComponent> getAssetComponents() {
        return assetComponents;
    }

    public void setAssetComponents(Set<AssetComponent> assetComponents) {
        this.assetComponents = assetComponents;
    }

    public Product getProductArchetype() {
        return productArchetype;
    }

    public void setProductArchetype(Product productArchetype) {
        this.productArchetype = productArchetype;
    }

    public String getAssetCode() {
        return assetCode;
    }

    public void setAssetCode(String assetCode) {
        this.assetCode = assetCode;
    }

    @Override
    public List<AssetClosure> getClosuresAsParent() {
        return closuresAsParent;
    }

    @Override
    public List<AssetClosure> getClosuresAsChild() {
        return closuresAsChild;
    }

    @Override
    public List<AssetClosure> getAllClosures() {
        return closureManager.getAllClosures();
    }

    @Override
    public AssetClosure attachToClosure(Asset parent, int depth) {
        return new AssetClosure(parent, this, depth);
    }

    @Override
    public void addClosure(@NotNull AssetClosure closure) {
        closureManager.addClosure(closure);
    }

    @Override
    public void attachToParent(Asset parent) {
        closureManager.attachParent(parent);
    }

    @Override
    public List<AssetClosure> detachFromParents() {
        return closureManager.detachParents();
    }

    @Override
    public Set<Asset> getAllNodes() {
        return closureManager.getAllNodes();
    }

    protected void setClosuresAsChild(List<AssetClosure> closuresAsChild) {
        this.closuresAsChild = closuresAsChild;
    }

    protected void setClosuresAsParent(List<AssetClosure> closuresAsParent) {
        this.closuresAsParent = closuresAsParent;
    }

    public Party getOwner() {
        return owner;
    }

    public void setOwner(Party owner) {
        this.owner = owner;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public AssetType getAssetType() {
        return assetType;
    }

    public void setAssetType(AssetType assetType) {
        this.assetType = assetType;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Asset asset)) return false;
        return Objects.equals(id, asset.getId());
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public String toString() {
        return "Asset{" +
                assetType +
                ": '" + name + "'" +
                '}';
    }

    @Override
    public AssetDto convertToDto() {
        return AssetDto.extract(this);
    }

    public Collection<AssetRole> getAssetRoles() {
        return assetRoles;
    }

    public void setAssetRoles(Collection<AssetRole> assetRoles) {
        this.assetRoles = assetRoles;
    }
}
