package com.futuredyme.Data.Generic.Physical.Asset;

import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureWithGraph;
import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@Entity
@Table(name = "asset_component_closure")
public class AssetComponentClosure implements ClosureWithGraph<AssetComponent, AssetComponentClosure, AssetComponentGraph> {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "parent_id", nullable = false)
    private AssetComponent parent;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "child_id", nullable = false)
    private AssetComponent child;

    @Column(name = "depth", nullable = false)
    private Integer depth;

    @Column(name = "attached")
    private Boolean attached = false;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "graph_id", nullable = false)
    private AssetComponentGraph graph;

    public AssetComponentClosure() {
    }

    public AssetComponentClosure(AssetComponent parent, AssetComponent child, Integer depth, AssetComponentGraph graph) {
        this.parent = parent;
        this.child = child;
        this.depth = depth;
        this.graph = graph;
    }

    public Boolean getAttached() {
        return attached;
    }

    public void setAttached(Boolean attached) {
        this.attached = attached;
    }

    @Override
    public List<AssetComponent> getNodes() {
        return List.of(parent, child);
    }

    @Override
    @NotNull
    public AssetComponentGraph getGraph() {
        return graph;
    }

    public void setGraph(AssetComponentGraph graph) {
        this.graph = graph;
    }

    @Override
    public AssetComponent getChild() {
        return child;
    }

    public void setChild(AssetComponent child) {
        this.child = child;
    }

    @Override
    public Integer getDepth() {
        return depth;
    }

    public void setDepth(Integer depth) {
        this.depth = depth;
    }

    @Override
    public AssetComponent getParent() {
        return parent;
    }

    public void setParent(AssetComponent parent) {
        this.parent = parent;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}