package com.futuredyme.Data.Generic.Physical.Commodity;

import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureGraph;
import jakarta.persistence.*;

import java.util.Collection;

@Entity
@Table(name = "commodity_type_graph")
public class CommodityTypeGraph implements ClosureGraph<CommodityType, CommodityTypeClosure, CommodityTypeGraph> {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "name", nullable = false, unique = true)
    private String name;

    @OneToOne(cascade = CascadeType.ALL, optional = false, orphanRemoval = true)
    @JoinColumn(name = "commodity_type_id", nullable = false, unique = true)
    private CommodityType root;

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

    @Override
    public CommodityType getRoot() {
        return root;
    }

    public void setRoot(CommodityType root) {
        this.root = root;
    }

    public Collection<CommodityTypeClosure> getCommodityTypeClosure() {
        return commodityTypeClosure;
    }

    public void setCommodityTypeClosure(Collection<CommodityTypeClosure> commodityTypeClosure) {
        this.commodityTypeClosure = commodityTypeClosure;
    }


}