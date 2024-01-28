package com.futuredyme.Generic.MetaData.Types;

import com.futuredyme.Generic.MetaData.Closures.ResourceTypeInheritance;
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
    private ResourceTypeInheritance resourceTypeInheritance;

    @OneToMany(mappedBy = "resourceTypeParent", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth ASC")
    private List<ResourceTypeInheritance> resourceTypeClosuresAsParent = new ArrayList<>();

    @OneToMany(mappedBy = "resourceTypeParent", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("depth ASC")
    private List<ResourceTypeInheritance> resourceTypeClosuresAsChild = new ArrayList<>();

    @ManyToOne
    @JoinColumn(name = "resource_unit_type_id")
    private ResourceUnitType resourceUnitType;

    public ResourceUnitType getResourceUnitType() {
        return resourceUnitType;
    }

    public void setResourceUnitType(ResourceUnitType resourceUnitType) {
        this.resourceUnitType = resourceUnitType;
    }

    public List<ResourceTypeInheritance> getResourceTypeClosuresAsChild() {
        return resourceTypeClosuresAsChild;
    }

    public void setResourceTypeClosuresAsChild(List<ResourceTypeInheritance> resourceTypeClosuresAsChild) {
        this.resourceTypeClosuresAsChild = resourceTypeClosuresAsChild;
    }

    public List<ResourceTypeInheritance> getResourceTypeClosuresAsParent() {
        return resourceTypeClosuresAsParent;
    }

    public void setResourceTypeClosuresAsParent(List<ResourceTypeInheritance> resourceTypeClosuresAsParent) {
        this.resourceTypeClosuresAsParent = resourceTypeClosuresAsParent;
    }

    public ResourceTypeInheritance getResourceTypeClosure() {
        return resourceTypeInheritance;
    }

    public void setResourceTypeClosure(ResourceTypeInheritance resourceTypeInheritance) {
        this.resourceTypeInheritance = resourceTypeInheritance;
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

}