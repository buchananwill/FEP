package com.futuredyme.Data.Generic.Physical.Component;

import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureGraph;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureWithGraph;
import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * {@link ComponentType} can be a classifier on the basis of functional interface; i.e. what can the component be used for?<br>
 * E.g. fixing/screw/pozi_head. <br>
 * {@link ComponentType} can be a classifier on the basis of its physical composition: e.g. steel screw, plastic screw.<br>
 * <strong>ComponentTypeClosure</strong> can also be used to show assembley hierarchies, i.e. what attaches to what.
 * Other classifications are permitted - the system is intentionally flexible.
 * */
@Entity
@Table(name = "component_type_closure")
public class ComponentTypeClosure implements ClosureWithGraph<ComponentType, ComponentTypeClosure, ComponentTypeGraph> {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "component_type_graph_id")
    private ComponentTypeGraph componentTypeGraph;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "parent_id", nullable = false)
    private ComponentType parent;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "child_id", nullable = false)
    private ComponentType child;

    @Column(name = "depth", nullable = false)
    private Integer depth;

    public ComponentTypeClosure() {
    }

    public ComponentTypeClosure(ComponentType parent, ComponentType child, Integer depth) {
        this.parent = parent;
        this.child = child;
        this.depth = depth;
    }

    public ComponentTypeClosure(ComponentType parent, ComponentType child, Integer depth, ComponentTypeGraph componentTypeGraph) {
        this.componentTypeGraph = componentTypeGraph;
        this.parent = parent;
        this.child = child;
        this.depth = depth;
    }

    public ComponentType getChild() {
        return child;
    }

    public void setChild(ComponentType child) {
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

    public ComponentType getParent() {
        return parent;
    }

    public void setParent(ComponentType parent) {
        this.parent = parent;
    }

    public ComponentTypeGraph getComponentTypeGraph() {
        return componentTypeGraph;
    }

    public void setComponentTypeGraph(ComponentTypeGraph componentTypeGraph) {
        this.componentTypeGraph = componentTypeGraph;
    }

    @Override
    public @NotNull ComponentTypeGraph getGraph() {
        return this.componentTypeGraph;
    }

    @Override
    public void setGraph(ComponentTypeGraph graph) {
        this.componentTypeGraph = graph;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    @Override
    public List<ComponentType> getNodes() {
        return List.of(parent, child);
    }



}