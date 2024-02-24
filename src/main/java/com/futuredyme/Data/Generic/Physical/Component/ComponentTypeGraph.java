package com.futuredyme.Data.Generic.Physical.Component;

import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureGraph;
import com.futuredyme.Data.Generic.MetaData.Relationships.ClosureNodeWithGraph;
import jakarta.persistence.*;

@Entity
@Table(name = "component_type_graph")
public class ComponentTypeGraph implements ClosureGraph<ComponentType, ComponentTypeClosure, ComponentTypeGraph> {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "name", length = 36)
    private String name;

    @OneToOne(mappedBy = "rootGraph", cascade = CascadeType.ALL, optional = false, orphanRemoval = true)
    private ComponentType root;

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

    protected ComponentTypeGraph() {
    }

    public ComponentTypeGraph(ComponentType root) {
        this.root = root;
    }

    @Override
    public ClosureNodeWithGraph<ComponentType, ComponentTypeClosure, ComponentTypeGraph> getRoot() {
        return root;
    }
}