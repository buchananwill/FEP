package com.futuredyme.GenericData.PhysicalEntities.Resources;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "resource_type")
public class ResourceType {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "resource_type_closure_id")
    private ResourceTypeClosure resourceTypeClosure;

    @OneToMany(mappedBy = "resourceTypeParent", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth ASC")
    private List<ResourceTypeClosure> resourceTypeClosuresAsParent = new ArrayList<>();

    @OneToMany(mappedBy = "resourceTypeParent", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth ASC")
    private List<ResourceTypeClosure> resourceTypeClosuresAsChild = new ArrayList<>();

    public List<ResourceTypeClosure> getResourceTypeClosuresAsChild() {
        return resourceTypeClosuresAsChild;
    }

    public void setResourceTypeClosuresAsChild(List<ResourceTypeClosure> resourceTypeClosuresAsChild) {
        this.resourceTypeClosuresAsChild = resourceTypeClosuresAsChild;
    }

    public List<ResourceTypeClosure> getResourceTypeClosuresAsParent() {
        return resourceTypeClosuresAsParent;
    }

    public void setResourceTypeClosuresAsParent(List<ResourceTypeClosure> resourceTypeClosuresAsParent) {
        this.resourceTypeClosuresAsParent = resourceTypeClosuresAsParent;
    }

    public ResourceTypeClosure getResourceTypeClosure() {
        return resourceTypeClosure;
    }

    public void setResourceTypeClosure(ResourceTypeClosure resourceTypeClosure) {
        this.resourceTypeClosure = resourceTypeClosure;
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}