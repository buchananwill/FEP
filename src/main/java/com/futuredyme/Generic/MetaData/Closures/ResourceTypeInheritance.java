package com.futuredyme.Generic.MetaData.Closures;

import com.futuredyme.Generic.MetaData.Types.ResourceType;
import jakarta.persistence.*;

@Entity
@Table(name = "resource_type_closure", uniqueConstraints = {
        @UniqueConstraint(name = "uc_resource_type_closure", columnNames = {"resource_type_parent_id", "resource_type_child_id"}),
        @UniqueConstraint(name = "uc_resource_type_single_parent_inheritance", columnNames = {"resource_type_child_id", "depth"})
})
public class ResourceTypeInheritance {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "resource_type_parent_id", nullable = false)
    private ResourceType resourceTypeParent;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "resource_type_child_id", nullable = false)
    private ResourceType resourceTypeChild;

    @Column(name = "depth", nullable = false)
    private Integer depth;

    public Integer getDepth() {
        return depth;
    }

    public void setDepth(Integer depth) {
        this.depth = depth;
    }

    public ResourceType getResourceTypeChild() {
        return resourceTypeChild;
    }

    public void setResourceTypeChild(ResourceType resourceTypeChild) {
        this.resourceTypeChild = resourceTypeChild;
    }

    public ResourceType getResourceTypeParent() {
        return resourceTypeParent;
    }

    public void setResourceTypeParent(ResourceType resourceTypeParent) {
        this.resourceTypeParent = resourceTypeParent;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}