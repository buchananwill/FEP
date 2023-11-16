package com.futuredyme.Data.Generic.Services;


import com.futuredyme.Data.Generic.Interfaces.IntegerIdentifiable;
import com.futuredyme.Data.Generic.PhysicalEntities.CircularHierarchyException;
import jakarta.persistence.*;
import org.hibernate.Session;

import java.util.*;

@Entity
public class ServiceProductCategoryType implements IntegerIdentifiable {

    @Column(unique = true)
    String name = "";
    @OneToMany(mappedBy = "serviceProductCategoryType")
    Set<ServiceProductCategory> serviceProductCategoryInstances = new HashSet<>();

    public Set<ServiceProductCategoryTypeClosure> getServiceProductCategoryTypeClosuresAsAncestor() {
        return serviceProductCategoryTypeClosuresAsAncestor;
    }

    public Set<ServiceProductCategoryTypeClosure> getServiceProductCategoryTypeClosuresAsDescendant() {
        return serviceProductCategoryTypeClosuresAsDescendant;
    }

    @Id
    @GeneratedValue
    private Integer serviceProductCategoryTypeId;

    @OneToMany(mappedBy = "ancestor", cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    private Set<ServiceProductCategoryTypeClosure> serviceProductCategoryTypeClosuresAsAncestor = new HashSet<>();
    @OneToMany(mappedBy = "descendant", cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    private Set<ServiceProductCategoryTypeClosure> serviceProductCategoryTypeClosuresAsDescendant = new HashSet<>();

    protected ServiceProductCategoryType() {
    }



    /**
     * Constructor must remain private and be accessed via the Builder, to ensure identity can be coupled to the persistence context.
     */
    private ServiceProductCategoryType(Builder builder) {
        setName(builder.name);

    }

    public Set<ServiceProductCategoryType> getAllParentTypes() {
        Set<ServiceProductCategoryType> allParents = new HashSet<>();
        ServiceProductCategoryType currentParentType = this.getParentType();
        while (currentParentType != null) {
            allParents.add(currentParentType);
            currentParentType = currentParentType.getParentType();
        }

        return allParents;
    }



    public ServiceProductCategoryType getParentType() {
        return serviceProductCategoryTypeClosuresAsDescendant.stream().filter(serviceProductCategoryTypeClosure -> serviceProductCategoryTypeClosure.getDepth() == 1).map(ServiceProductCategoryTypeClosure::getAncestor).findFirst().orElse(null);
    }


    public void setParentType(ServiceProductCategoryType parentType) {
        Set<ServiceProductCategoryType> allParents = parentType.getAllParentTypes();
        if (allParents.contains(this))
            throw new CircularHierarchyException("Circular hierarchy detected: " + this + " is already parent of " + parentType);

        cascadeParentClosures(parentType);
    }

    private void cascadeParentClosures(ServiceProductCategoryType parentType) {
        // Closure relationship mapping
        ServiceProductCategoryType nextParent = parentType;
        int depth = 1;
        while (nextParent != null) {
            ServiceProductCategoryTypeClosure serviceProductCategoryTypeClosure = new ServiceProductCategoryTypeClosure(nextParent, this, depth);

            serviceProductCategoryTypeClosuresAsDescendant.add(serviceProductCategoryTypeClosure);
            nextParent.serviceProductCategoryTypeClosuresAsAncestor.add(serviceProductCategoryTypeClosure);
            nextParent = nextParent.getParentType();
            depth++;
        }

    }

    public Set<ServiceProductCategory> getServiceProductCategoryInstances() {
        return serviceProductCategoryInstances;
    }

    public void setServiceProductCategoryInstances(Set<ServiceProductCategory> conceptualAssetsOfType) {
        this.serviceProductCategoryInstances = conceptualAssetsOfType;
    }

    public Integer getId() {
        return serviceProductCategoryTypeId;
    }


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;

    }

    public List<ServiceProductCategoryType> getAllDescendants() {
        return serviceProductCategoryTypeClosuresAsAncestor.stream().filter(serviceProductCategoryTypeClosure -> serviceProductCategoryTypeClosure.getAncestor().equals(this) && serviceProductCategoryTypeClosure.getDepth() > 0).map(ServiceProductCategoryTypeClosure::getDescendant).toList();
    }

    @PrePersist
    public void setGenericName() {
        if (name.isEmpty()) name = "unnamed conceptual asset type";
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServiceProductCategoryType that)) return false;
        return Objects.equals(name, that.getName());

    }

    @Override
    public String toString() {
        return "ServiceProductCategoryType{" + "'" + name + '\'' + '}';
    }


    public static class Builder{
        private final Session session;
        public ServiceProductCategoryType parentType = null;
        private String name = null;

        public Builder(Session session) {
            this.session = session;
        }

        public Builder setParentType(ServiceProductCategoryType parentType) {
            this.parentType = parentType;
            return this;
        }

        public Builder setName(String name) {
            this.name = name;
            return this;
        }

        public ServiceProductCategoryType build() {
            if (name == null) throw new IllegalArgumentException("No Name Supplied: " + this);

            ServiceProductCategoryType serviceProductCategoryType = new ServiceProductCategoryType(this);
            session.persist(serviceProductCategoryType);

            ServiceProductCategoryTypeClosure serviceProductCategoryTypeClosure = new ServiceProductCategoryTypeClosure(serviceProductCategoryType, serviceProductCategoryType, 0);
            serviceProductCategoryType.serviceProductCategoryTypeClosuresAsAncestor.add(serviceProductCategoryTypeClosure);
            serviceProductCategoryType.serviceProductCategoryTypeClosuresAsDescendant.add(serviceProductCategoryTypeClosure);

            if (parentType != null) {
                serviceProductCategoryType.cascadeParentClosures(parentType);
            }

            return serviceProductCategoryType;
        }
    }

}
