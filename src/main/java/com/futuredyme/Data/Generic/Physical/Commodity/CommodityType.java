package com.futuredyme.Data.Generic.Physical.Commodity;

import com.futuredyme.Data.Generic.MetaData.Relationships.*;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * <strong>Commodity Type</strong> can be a classifier on the basis of functional interface; i.e. what can the commodity be used for?<br>
 * E.g. fuel, lubricant, cleaning, raw material for a production process. <br>
 * CommodityType can also be a classifier on the basis of its physical composition.
 * */
@Entity
@Table(name = "commodity_type")
public class CommodityType implements ClosureNodeWithGraph<CommodityType, CommodityTypeClosure, CommodityTypeGraph> {


    @OneToOne(mappedBy = "root", cascade = CascadeType.ALL, optional = false, orphanRemoval = true)
    private CommodityTypeGraph rootGraph;


    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "name", unique = true, length = 100)
    private String name;

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth ASC")
    private List<CommodityTypeClosure> closuresAsParent = new ArrayList<>();

    @OneToMany(mappedBy = "child", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth ASC")
    private List<CommodityTypeClosure> closuresAsChild = new ArrayList<>();

    @Transient
    private final ClosureManagerWithGraph<CommodityType, CommodityTypeClosure, CommodityTypeGraph> closureManager;

    public CommodityType() {
        closureManager = new ClosureManagerWithGraph<>(this);
    }



    public CommodityTypeGraph getRootGraph() {
        return rootGraph;
    }

    public void setRootGraph(CommodityTypeGraph rootGraph) {
        this.rootGraph = rootGraph;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }


    @Override
    public List<CommodityTypeClosure> getClosuresAsChild() {
        return closuresAsChild;
    }


    @Override
    public List<CommodityTypeClosure> getClosuresAsParent() {
        return closuresAsParent;
    }

    @Override
    public List<CommodityTypeClosure> getAllClosures() {
        return closureManager.getAllClosures();
    }

    @Override
    public CommodityTypeClosure attachToClosure(CommodityType parent, int depth) {
        return new CommodityTypeClosure(parent, this, depth, parent.getRootGraph());
    }



    @Override
    public CommodityTypeClosure attachToClosure(CommodityType parent, Integer depth, CommodityTypeGraph graph) {
        return new CommodityTypeClosure(parent, this, depth, graph);
    }

    @Override
    public List<CommodityTypeClosure> getClosuresAsChild(CommodityTypeGraph graph) {
        return closureManager.filterClosuresForGraph(this.closuresAsChild, graph);
    }

    @Override
    public List<CommodityTypeClosure> getAllClosures(CommodityTypeGraph graph) {
        return closureManager.getAllClosures(graph);
    }

    @Override
    public List<CommodityTypeClosure> getClosuresAsParent(CommodityTypeGraph graph) {
        return closureManager.filterClosuresForGraph(closuresAsParent, graph);
    }

    @Override
    public Set<CommodityType> getAllNodes(CommodityTypeGraph graph) {
        return closureManager.filterClosuresForGraph(getAllClosures(), graph)
                .stream().map(CommodityTypeClosure::getNodes)
                .flatMap(List::stream)
                .collect(Collectors.toSet());
    }

    @Override
    public void attachToParent(CommodityType parent, CommodityTypeGraph graph) {
        closureManager.attachParent(parent, graph);
    }

    @Override
    public void addClosure(CommodityTypeClosure closure) {
        closureManager.addClosure(closure);
    }

    @Override
    public void attachToParent(CommodityType parent) {
        closureManager.attachParent(parent, parent.getRootGraph());
    }

    @Override
    public List<CommodityTypeClosure> detachFromParents() {
        return closureManager.detachParents();
    }

    @Override
    public Set<CommodityType> getAllNodes() {
        return closureManager.getAllNodes();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}