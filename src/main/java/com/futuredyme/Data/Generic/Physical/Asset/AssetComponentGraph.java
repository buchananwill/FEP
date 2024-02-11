/*
package com.futuredyme.Data.Generic.Physical.Asset;

import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureGraph;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureNodeWithGraph;
import com.futuredyme.Data.Generic.MetaData.Relationships.GraphType;
import jakarta.persistence.*;

import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "asset_component_graph", uniqueConstraints = {
        @UniqueConstraint(name = "uc_asset_component_graph", columnNames = {"graph_type_id", "asset_id"})
})
public class AssetComponentGraph implements ClosureGraph<AssetComponent, AssetComponentClosure, AssetComponentGraph> {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "graph_type_id")
    private GraphType graphType;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "asset_id", nullable = false)
    private Asset asset;

    @Override
    public ClosureNodeWithGraph<AssetComponent, AssetComponentClosure, AssetComponentGraph> getRoot() {
        return closures.stream().min(Comparator.comparing(acc -> acc.getParent().getClosuresAsChild().size())).map(AssetComponentClosure::getParent).orElse(null);
    }

    @OneToMany(mappedBy = "graph", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<AssetComponentClosure> closures = new LinkedHashSet<>();

    public Asset getAsset() {
        return asset;
    }

    public void setAsset(Asset asset) {
        this.asset = asset;
    }

    public GraphType getGraphType() {
        return graphType;
    }

    public void setGraphType(GraphType graphType) {
        this.graphType = graphType;
    }

    public Set<AssetComponentClosure> getClosures() {
        return closures;
    }

    public void setClosures(Set<AssetComponentClosure> closures) {
        this.closures = closures;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}

 */