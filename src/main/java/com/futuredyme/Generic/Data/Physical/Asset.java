package com.futuredyme.Generic.Data.Physical;

import com.futuredyme.Generic.Data.Party.Party;
import com.futuredyme.Generic.MetaData.Relationships.*;
import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * <strong>Asset</strong> maps to a specific unique instance of a physical thing.
 * Assets can be part of other assets, but cannot be part of multiple assets simultaneously.
 * The hierarchies are mapped via {@link AssetClosure}.
 * */
@Entity
@Table(name = "asset")
@Inheritance(strategy = InheritanceType.JOINED)
public class Asset implements ClosureNode<Asset, AssetClosure> {

    @Transient
    ClosureManager<Asset, AssetClosure> closureManager = new ClosureManager<>(this);

    @Id
    @GeneratedValue
    private Long id;

    private String name;

    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private AssetType assetType;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private Party owner;

    @OneToMany(mappedBy = "assetParent", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth ASC")
    private List<AssetClosure> closuresAsParent = new ArrayList<>();
    @OneToMany(mappedBy = "assetChild")
    @OrderBy("depth ASC")
    private List<AssetClosure> closuresAsChild = new ArrayList<>();

    public Asset() {
    }

    @Override
    public Set<Asset> getAllNodes() {
        return closuresAsParent.get(0).getParent().getAllClosures().stream().map(Closure::getNodes).flatMap(List::stream).collect(Collectors.toSet());
    }

    public Asset(String name, AssetType assetType, Party owner) {
        AssetClosure assetClosure = new AssetClosure(this, this, 0);
        closuresAsChild.add(assetClosure);
        closuresAsParent.add(assetClosure);
        this.name = name;
        this.assetType = assetType;
        this.owner = owner;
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
    public void addClosure(@NotNull AssetClosure assetClosure) {
        closureManager.addClosure(assetClosure);
    }

    @Override
    public void addParent(Asset parent) {
        closureManager.attachToParent(parent);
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

    protected void setClosuresAsChild(List<AssetClosure> closuresAsChild) {
        this.closuresAsChild = closuresAsChild;
    }
}
