package com.futuredyme.Data.Generic.Physical.Commodity;

import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureGraph;
import jakarta.persistence.*;

import java.util.Collection;

@Entity
@Table(name = "commodity_graph")
public class CommodityTypeGraph implements ClosureGraph<CommodityType, CommodityTypeClosure, CommodityTypeGraph> {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "name", nullable = false, unique = true)
    private String name;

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

    @OneToMany(mappedBy = "commodityTypeGraph")
    private Collection<CommodityTypeClosure> commodityTypeClosure;

    public Collection<CommodityTypeClosure> getCommodityTypeClosure() {
        return commodityTypeClosure;
    }

    public void setCommodityTypeClosure(Collection<CommodityTypeClosure> commodityTypeClosure) {
        this.commodityTypeClosure = commodityTypeClosure;
    }
}