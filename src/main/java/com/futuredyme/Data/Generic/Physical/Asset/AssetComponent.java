package com.futuredyme.Data.Generic.Physical.Asset;

import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureManager;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureNode;
import com.futuredyme.Data.Generic.Physical.AttachmentProperties;
import com.futuredyme.Data.Generic.Physical.Component.Component;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "asset_component")
public class AssetComponent implements ClosureNode<AssetComponent, AssetComponentClosure> {

    @Transient
    private final ClosureManager<AssetComponent, AssetComponentClosure> closureManager;
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "asset_id", nullable = false)
    private Asset asset;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "component_id", nullable = false)
    private Component component;
    @Embedded
    private AttachmentProperties attachmentTimes = new AttachmentProperties();
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth ASC")
    private List<AssetComponentClosure> closuresAsParent = new ArrayList<>();
    @OneToMany(mappedBy = "child", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth ASC")
    private List<AssetComponentClosure> closuresAsChild = new ArrayList<>();

    public AssetComponent() {
        closureManager = new ClosureManager<>(this);
    }

    public AssetComponent(Asset asset, Component component) {
        this.asset = asset;
        this.component = component;
        asset.getAssetComponents().add(this);
        component.getAssetComponents().add(this);
        closureManager = new ClosureManager<>(this);
        closureManager.addRecursiveRelationship();
    }

    public AttachmentProperties getAttachment() {
        return attachmentTimes;
    }

    public void setAttachment(AttachmentProperties attachmentTimes) {
        this.attachmentTimes = attachmentTimes;
    }

    public List<AssetComponentClosure> getClosuresAsParent() {
        return closuresAsParent;
    }

    public List<AssetComponentClosure> getClosuresAsChild() {
        return closuresAsChild;
    }

    @Override
    public List<AssetComponentClosure> getAllClosures() {
        return closureManager.getAllClosures();
    }

    @Override
    public AssetComponentClosure attachToClosure(AssetComponent parent, int depth) {
        return new AssetComponentClosure(parent, this, depth);
    }

    @Override
    public void addClosure(AssetComponentClosure closure) {
        closureManager.addClosure(closure);
    }

    @Override
    public void attachToParent(AssetComponent parent) {
        closureManager.attachParent(parent);
    }

    @Override
    public List<AssetComponentClosure> detachFromParents() {
        return closureManager.detachParents();
    }

    @Override
    public Set<AssetComponent> getAllNodes() {
        return closureManager.getAllNodes();
    }







    public void setClosuresAsChild(List<AssetComponentClosure> closuresAsChild) {
        this.closuresAsChild = closuresAsChild;
    }

    public void setClosuresAsParent(List<AssetComponentClosure> closuresAsParent) {
        this.closuresAsParent = closuresAsParent;
    }


    public Component getComponent() {
        return component;
    }

    public void setComponent(Component component) {
        this.component = component;
    }

    public Asset getAsset() {
        return asset;
    }

    public void setAsset(Asset asset) {
        this.asset = asset;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}