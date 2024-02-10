package com.futuredyme.Data.Generic.Physical.Asset;

import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureManagerWithGraph;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureNodeWithGraph;
import com.futuredyme.Data.Generic.Physical.Attachment;
import com.futuredyme.Data.Generic.Physical.Component.Component;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "asset_component")
public class AssetComponent implements ClosureNodeWithGraph<AssetComponent, AssetComponentClosure, AssetComponentGraph> {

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
    private Attachment attachment = new Attachment();

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "root_graph_id")
    private AssetComponentGraph rootGraph;
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth ASC")
    private List<AssetComponentClosure> closuresAsParent = new ArrayList<>();
    @OneToMany(mappedBy = "child", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth ASC")
    private List<AssetComponentClosure> closuresAsChild = new ArrayList<>();

    @Transient
    private final ClosureManagerWithGraph<AssetComponent, AssetComponentClosure, AssetComponentGraph> closureManagerWithGraph;

    public Attachment getAttachment() {
        return attachment;
    }

    public void setAttachment(Attachment attachment) {
        this.attachment = attachment;
    }

    public AssetComponent() {
        closureManagerWithGraph = new ClosureManagerWithGraph<>(this);
    }

    public AssetComponent(Asset asset, Component component) {
        this.asset = asset;
        this.component = component;
        asset.getAssetComponents().add(this);
        component.getAssetComponents().add(this);
        closureManagerWithGraph = new ClosureManagerWithGraph<>(this, asset.getAssetComponentGraph());
        closureManagerWithGraph.addRecursiveRelationship();
    }



    public List<AssetComponentClosure> getClosuresAsParent() {
        return closuresAsParent;
    }

    public List<AssetComponentClosure> getClosuresAsChild() {
        return closuresAsChild;
    }

    @Override
    public List<AssetComponentClosure> getAllClosures() {
        return closureManagerWithGraph.getAllClosures();
    }

    @Override
    public AssetComponentClosure attachToClosure(AssetComponent parent, int depth) {
        return new AssetComponentClosure(parent, this, depth, asset.getAssetComponentGraph());
    }

    @Override
    public void addClosure(AssetComponentClosure closure) {
        closureManagerWithGraph.addClosure(closure);
    }

    @Override
    public void attachToParent(AssetComponent parent) {
        closureManagerWithGraph.attachParent(parent, asset.getAssetComponentGraph());
    }

    @Override
    public List<AssetComponentClosure> detachFromParents() {
        return closureManagerWithGraph.detachParents();
    }

    @Override
    public Set<AssetComponent> getAllNodes() {
        return closureManagerWithGraph.getAllNodes();
    }

    @Override
    public AssetComponentClosure attachToClosure(AssetComponent parent, Integer depth, AssetComponentGraph graph) {
        return new AssetComponentClosure(parent, this, depth, graph);
    }

    @Override
    public List<AssetComponentClosure> getClosuresAsChild(AssetComponentGraph graph) {
        return closureManagerWithGraph.filterClosuresForGraph(getClosuresAsChild(), graph);
    }

    @Override
    public List<AssetComponentClosure> getAllClosures(AssetComponentGraph graph) {
        return closureManagerWithGraph.getAllClosures(graph);
    }

    @Override
    public List<AssetComponentClosure> getClosuresAsParent(AssetComponentGraph graph) {
        return closureManagerWithGraph.filterClosuresForGraph(getClosuresAsParent(), graph);
    }

    @Override
    public Set<AssetComponent> getAllNodes(AssetComponentGraph graph) {
        return closureManagerWithGraph.getAllNodes(graph);
    }

    @Override
    public void attachToParent(AssetComponent parent, AssetComponentGraph graph) {
        closureManagerWithGraph.attachParent(parent, graph);
    }

    public void setClosuresAsChild(List<AssetComponentClosure> closuresAsChild) {
        this.closuresAsChild = closuresAsChild;
    }

    public void setClosuresAsParent(List<AssetComponentClosure> closuresAsParent) {
        this.closuresAsParent = closuresAsParent;
    }

    @Override
    public AssetComponentGraph getRootGraph() {
        return rootGraph;
    }

    public void setRootGraph(AssetComponentGraph rootGraph) {
        this.rootGraph = rootGraph;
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