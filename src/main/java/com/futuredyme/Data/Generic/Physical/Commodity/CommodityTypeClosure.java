package com.futuredyme.Data.Generic.Physical.Commodity;

import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureGraph;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureWithGraph;
import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * <strong>Commodity</strong> can be part of multiple types trees.<br>
 * */
@Entity
@Table(name = "commodity_type_closure", uniqueConstraints = {
        @UniqueConstraint(name = "uc_commodity_type_closure", columnNames = {"parent_id", "child_id"})
})
public class CommodityTypeClosure implements ClosureWithGraph<CommodityType, CommodityTypeClosure, CommodityTypeGraph> {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "parent_id", nullable = false)
    private CommodityType parent;
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "child_id", nullable = false)
    private CommodityType child;
    @Column(name = "depth", nullable = false)
    private Integer depth;
    @ManyToOne
    @JoinColumn(name = "commodity_graph_id")
    private CommodityTypeGraph commodityTypeGraph;

    public CommodityTypeClosure() {
    }

    public CommodityTypeClosure(CommodityType parent, CommodityType child, Integer depth) {
        this.parent = parent;
        this.child = child;
        this.depth = depth;
    }

    public CommodityTypeClosure(CommodityType parent, CommodityType child, Integer depth, CommodityTypeGraph commodityTypeGraph) {
        this.parent = parent;
        this.child = child;
        this.depth = depth;
        this.commodityTypeGraph = commodityTypeGraph;
    }

    public CommodityTypeGraph getCommodityGraph() {
        return commodityTypeGraph;
    }

    public void setCommodityGraph(CommodityTypeGraph commodityTypeGraph) {
        this.commodityTypeGraph = commodityTypeGraph;
    }

    public CommodityType getChild() {
        return child;
    }

    public void setChild(CommodityType child) {
        this.child = child;
    }

    public Integer getDepth() {
        return depth;
    }

    @Override
    public Float getWeighting() {
        return 1F;
    }

    public void setDepth(Integer depth) {
        this.depth = depth;
    }

    public CommodityType getParent() {
        return parent;
    }

    public void setParent(CommodityType parent) {
        this.parent = parent;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public List<CommodityType> getNodes() {
        return List.of(parent, child);
    }

    @Override
    public @NotNull CommodityTypeGraph getGraph() {
        return commodityTypeGraph;
    }

    @Override
    public void setGraph(CommodityTypeGraph graph) {
        this.commodityTypeGraph = graph;
    }

}