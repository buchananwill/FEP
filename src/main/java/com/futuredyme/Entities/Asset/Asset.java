package com.futuredyme.Entities.Asset;

import com.futuredyme.Dto.Generic.Types.AssetTypeDto;
import com.futuredyme.Entities.Interfaces.EntityWithType;
import com.futuredyme.Entities.Interfaces.Nameable;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Closures.ClosureManager;
import com.futuredyme.Entities.Closures.ClosureNode;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Roles.Asset.AssetRole;
import com.futuredyme.Entities.Roles.Asset.AssetRoleAvailability;
import com.futuredyme.Entities.Roles.Asset.AssetRoleType;
import com.futuredyme.Entities.Roles.Asset.AssetRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Dto.Generic.Secondary.AssetDto;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleAvailability;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.RoleAvailability;
import com.futuredyme.Entities.Roles.ResourceWithAvailability;
import com.futuredyme.EntityViews.ResourceRequirementItemWithClassification;
import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.NaturalId;
import org.hibernate.envers.Audited;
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
public class Asset implements
        ClosureNode<Asset, AssetClosure>,
        SelfSerializing<Asset, AssetDto, Long>,
        EntityWithType<Asset, AssetType, AssetTypeDto>,
        ResourceWithAvailability<AssetRole>,
        Nameable

{

    public static final String CAMEL_CASE = "asset";
    @Transient
    private final ClosureManager<Asset, AssetClosure> closureManager = new ClosureManager<>(this, AssetClosure::new);
    @Id
    @GeneratedValue
    private Long id;
    @Column(name = "asset_code", unique = true)
    @NaturalId
    private String assetCode;
    private String name;
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "type_id")
    private AssetType type;
    @ManyToOne()
    @JoinColumn(name = "owner_id")
    private Party owner;

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth ASC")
    private List<AssetClosure> closuresAsParent = new ArrayList<>();

    @OneToMany(mappedBy = "child", cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @OrderBy("depth ASC")
    private List<AssetClosure> closuresAsChild = new ArrayList<>();

    @OneToMany(mappedBy = "asset", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private List<AssetRoleTypeWorkTaskTypeSuitability> assetRoleTypeWorkTaskTypeSuitabilities = new ArrayList<>();
    @Getter
    @OneToMany(mappedBy = "asset")
    private Collection<AssetRole> assetRoles = new ArrayList<>();
    @Getter
    @OneToMany(mappedBy = "asset")
    private Collection<AssetRoleAvailability> assetRoleAvailabilities = new ArrayList<>();

    protected Asset() {
    }


    public Asset(String name) {
        withName(name);
    }

    private void withName(String name) {
        this.name = name;
        closureManager.addRecursiveRelationship();
    }

    public Asset(String name, AssetType type) {
        withName(name);
        this.type = type;
    }

    public Asset(String name, AssetType type, Party owner) {
        withName(name);
        withType(type);
        this.owner = owner;
    }

    private void withType(AssetType type) {
        this.type = type;
        this.type.getEntities().add(this);
    }

    public List<AssetRoleTypeWorkTaskTypeSuitability> getAssetRoleTypeWorkTaskTypeSuitabilities() {
        return assetRoleTypeWorkTaskTypeSuitabilities;
    }

    public void setAssetRoleTypeWorkTaskTypeSuitabilities(List<AssetRoleTypeWorkTaskTypeSuitability> assetRoleTypeWorkTaskTypeSuitabilities) {
        this.assetRoleTypeWorkTaskTypeSuitabilities = assetRoleTypeWorkTaskTypeSuitabilities;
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
    public ClosureManager<Asset, AssetClosure> getClosureManager() {
        return this.closureManager;
    }

    public List<AssetClosure> getAllClosures() {
        return closureManager.getAllClosures();
    }

    public void addClosure(@NotNull AssetClosure closure) {
        closureManager.addClosure(closure);
    }

    public void attachToParent(Asset parent) {
        closureManager.attachToParent(parent);
    }

    public List<AssetClosure> detachFromParents() {
        return closureManager.detachFromParents();
    }

    public Set<Asset> getAllNodes() {
        return closureManager.getAllNodes();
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

    public AssetType getType() {
        return type;
    }

    public void setType(AssetType type) {
        this.type = type;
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
                type +
                ": '" + name + "'" +
                '}';
    }

    @Override
    public AssetDto convertToDto() {
        return AssetDto.extract(this);
    }

    public Optional<AssetRole> getAssetRole(AssetRoleType assetRoleType) {
        return getAssetRoles().stream()
                .filter(pr -> pr.getType().equals(assetRoleType))
                .findFirst();
    }


    @Override
    public List<RoleAvailability<AssetRole>> getRoleAvailabilities(ResourceRequirementItemWithClassification<AssetRole> requirementItemWithClassification) {
        Long resourceRoleTypeId = requirementItemWithClassification.getResourceRoleTypeId();
        return getRoleAvailabilities()
                .stream()
                .filter(pra -> pra.getEntityA().getType().getId().equals(resourceRoleTypeId))
                .toList();
    }

    @Override
    public List<RoleAvailability<AssetRole>> getRoleAvailabilities() {
        return new ArrayList<>(assetRoleAvailabilities);
    }
}
