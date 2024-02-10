package com.futuredyme.Data.Generic.MetaData.Relationships;

import com.futuredyme.Data.Generic.Physical.Asset.AssetComponentGraph;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "graph_type")
public class GraphType {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "name", nullable = false, unique = true, length = 36)
    private String name;

    @OneToMany(mappedBy = "graphType", orphanRemoval = true)
    private List<AssetComponentGraph> assetComponentGraphs = new ArrayList<>();

    public List<AssetComponentGraph> getAssetComponentGraphs() {
        return assetComponentGraphs;
    }

    public void setAssetComponentGraphs(List<AssetComponentGraph> assetComponentGraphs) {
        this.assetComponentGraphs = assetComponentGraphs;
    }

    public GraphType() {
    }

    public GraphType(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}