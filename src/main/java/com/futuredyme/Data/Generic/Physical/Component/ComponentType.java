package com.futuredyme.Data.Generic.Physical.Component;

import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureManagerWithGraph;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureNodeWithGraph;
import jakarta.persistence.*;
import org.hibernate.annotations.NaturalId;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Entity
@Table(name = "component_type")
public class ComponentType implements ClosureNodeWithGraph<ComponentType, ComponentTypeClosure, ComponentTypeGraph> {


    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @NaturalId
    @Column(name = "type_code", unique = true, length = 36)
    private String typeCode;

    @Column(name = "name", length = 36)
    private String name;

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth ASC")
    private List<ComponentTypeClosure> closuresAsParent = new ArrayList<>();

    @OneToMany(mappedBy = "child", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth ASC")
    private List<ComponentTypeClosure> closuresAsChild = new ArrayList<>();

    @Transient
    private final ClosureManagerWithGraph<ComponentType, ComponentTypeClosure, ComponentTypeGraph> closureManager = new ClosureManagerWithGraph<>(this);


    @OneToOne(cascade = CascadeType.ALL, optional = false, orphanRemoval = true)
    @JoinColumn(name = "root_graph_id", nullable = false, unique = true)
    private ComponentTypeGraph rootGraph = new ComponentTypeGraph(this);

    public ComponentType(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public ComponentType() {
    }



    @Override
    public List<ComponentTypeClosure> getClosuresAsParent() {
        return closuresAsParent;
    }

    @Override
    public List<ComponentTypeClosure> getClosuresAsChild() {
        return closuresAsChild;
    }

    @Override
    public List<ComponentTypeClosure> getAllClosures() {
        return closureManager.getAllClosures();
    }

    @Override
    public ComponentTypeClosure attachToClosure(ComponentType parent, int depth) {
        return new ComponentTypeClosure(parent, this, depth, parent.getRootGraph());
    }


    @Override
    public ComponentTypeGraph getRootGraph() {
        return rootGraph;
    }


    @Override
    public void addClosure(ComponentTypeClosure closure) {
        closureManager.addClosure(closure);
    }

    @Override
    public void attachToParent(ComponentType parent) {
        closureManager.attachParent(parent, parent.getRootGraph());
    }

    @Override
    public List<ComponentTypeClosure> detachFromParents() {
        return getClosuresAsChild().stream().filter(c -> !c.getParent().equals(this))
                .toList()
                .stream()
                .map(ComponentTypeClosure::getComponentTypeGraph)
                .distinct()
                .map(closureManager::detachParents)
                .flatMap(List::stream)
                .toList();
    }

    @Override
    public Set<ComponentType> getAllNodes() {
        return closureManager.getAllNodes();
    }



    @Override
    public ComponentTypeClosure attachToClosure(ComponentType parent, Integer depth, ComponentTypeGraph graph) {
        return new ComponentTypeClosure(parent, this, depth, graph);
    }

    @Override
    public List<ComponentTypeClosure> getClosuresAsChild(ComponentTypeGraph graph) {
        return closureManager.filterClosuresForGraph(this.closuresAsChild, graph);
    }

    @Override
    public List<ComponentTypeClosure> getAllClosures(ComponentTypeGraph graph) {
        return closureManager.getAllClosures(graph);
    }

    @Override
    public List<ComponentTypeClosure> getClosuresAsParent(ComponentTypeGraph graph) {
        return closureManager.filterClosuresForGraph(this.closuresAsParent, graph);
    }

    @Override
    public Set<ComponentType> getAllNodes(ComponentTypeGraph graph) {
        return closureManager.filterClosuresForGraph(getAllClosures(), graph)
                .stream().map(ComponentTypeClosure::getNodes)
                .flatMap(List::stream)
                .collect(Collectors.toSet());
    }

    @Override
    public void attachToParent(ComponentType parent, ComponentTypeGraph graph) {
        closureManager.attachParent(parent, graph);
    }

    public String getTypeCode() {
        return typeCode;
    }

    public void setTypeCode(String typeCode) {
        this.typeCode = typeCode;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}