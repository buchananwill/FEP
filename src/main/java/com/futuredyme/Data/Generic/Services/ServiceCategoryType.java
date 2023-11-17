package com.futuredyme.Data.Generic.Services;


import com.futuredyme.Data.Generic.Interfaces.IntegerIdentifiable;
import com.futuredyme.Data.Generic.PhysicalEntities.CircularHierarchyException;
import jakarta.persistence.*;
import org.hibernate.Session;

import java.util.*;

@Entity
public class ServiceCategoryType implements IntegerIdentifiable {

    @Column(unique = true)
    String name = "";
    @OneToMany(mappedBy = "serviceCategoryType")
    Set<ServiceCategory> serviceCategoryInstances = new HashSet<>();

    public Set<ServiceCategoryTypeClosure> getServiceCategoryTypeClosuresAsAncestor() {
        return serviceCategoryTypeClosuresAsAncestor;
    }

    public Set<ServiceCategoryTypeClosure> getServiceCategoryTypeClosuresAsDescendant() {
        return serviceCategoryTypeClosuresAsDescendant;
    }

    @Id
    @GeneratedValue
    private Integer id;

    @OneToMany(mappedBy = "ancestor", cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    private Set<ServiceCategoryTypeClosure> serviceCategoryTypeClosuresAsAncestor = new HashSet<>();
    @OneToMany(mappedBy = "descendant", cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    private Set<ServiceCategoryTypeClosure> serviceCategoryTypeClosuresAsDescendant = new HashSet<>();

    protected ServiceCategoryType() {
    }



    /**
     * Constructor must remain private and be accessed via the Builder, to ensure identity can be coupled to the persistence context.
     */
    private ServiceCategoryType(Builder builder) {
        setName(builder.name);

    }

    public Set<ServiceCategoryType> getAllParentTypes() {
        Set<ServiceCategoryType> allParents = new HashSet<>();
        ServiceCategoryType currentParentType = this.getParentType();
        while (currentParentType != null) {
            allParents.add(currentParentType);
            currentParentType = currentParentType.getParentType();
        }

        return allParents;
    }



    public ServiceCategoryType getParentType() {
        return serviceCategoryTypeClosuresAsDescendant.stream().filter(serviceProductCategoryTypeClosure -> serviceProductCategoryTypeClosure.getDepth() == 1).map(ServiceCategoryTypeClosure::getAncestor).findFirst().orElse(null);
    }


    public void setParentType(ServiceCategoryType parentType) {
        Set<ServiceCategoryType> allParents = parentType.getAllParentTypes();
        if (allParents.contains(this))
            throw new CircularHierarchyException("Circular hierarchy detected: " + this + " is already parent of " + parentType);

        cascadeParentClosures(parentType);
    }

    private void cascadeParentClosures(ServiceCategoryType parentType) {
        // Closure relationship mapping
        ServiceCategoryType nextParent = parentType;
        int depth = 1;
        while (nextParent != null) {
            ServiceCategoryTypeClosure serviceProductCategoryTypeClosure = new ServiceCategoryTypeClosure(nextParent, this, depth);

            serviceCategoryTypeClosuresAsDescendant.add(serviceProductCategoryTypeClosure);
            nextParent.serviceCategoryTypeClosuresAsAncestor.add(serviceProductCategoryTypeClosure);
            nextParent = nextParent.getParentType();
            depth++;
        }

    }

    public Set<ServiceCategory> getServiceProductCategoryInstances() {
        return serviceCategoryInstances;
    }

    public void setServiceProductCategoryInstances(Set<ServiceCategory> conceptualAssetsOfType) {
        this.serviceCategoryInstances = conceptualAssetsOfType;
    }

    public Integer getId() {
        return id;
    }


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;

    }

    public List<ServiceCategoryType> getAllDescendants() {
        return serviceCategoryTypeClosuresAsAncestor.stream().filter(serviceProductCategoryTypeClosure -> serviceProductCategoryTypeClosure.getAncestor().equals(this) && serviceProductCategoryTypeClosure.getDepth() > 0).map(ServiceCategoryTypeClosure::getDescendant).toList();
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
        if (!(o instanceof ServiceCategoryType that)) return false;
        return Objects.equals(name, that.getName());

    }

    @Override
    public String toString() {
        return "ServiceCategoryType{" + "'" + name + '\'' + '}';
    }


    public static class Builder{
        private final Session session;
        public ServiceCategoryType parentType = null;
        private String name = null;

        public Builder(Session session) {
            this.session = session;
        }

        public Builder setParentType(ServiceCategoryType parentType) {
            this.parentType = parentType;
            return this;
        }

        public Builder setName(String name) {
            this.name = name;
            return this;
        }

        public ServiceCategoryType build() {
            if (name == null) throw new IllegalArgumentException("No Name Supplied: " + this);

            ServiceCategoryType serviceCategoryType = new ServiceCategoryType(this);
            session.persist(serviceCategoryType);

            ServiceCategoryTypeClosure serviceProductCategoryTypeClosure = new ServiceCategoryTypeClosure(serviceCategoryType, serviceCategoryType, 0);
            serviceCategoryType.serviceCategoryTypeClosuresAsAncestor.add(serviceProductCategoryTypeClosure);
            serviceCategoryType.serviceCategoryTypeClosuresAsDescendant.add(serviceProductCategoryTypeClosure);

            if (parentType != null) {
                serviceCategoryType.cascadeParentClosures(parentType);
            }

            return serviceCategoryType;
        }
    }

}
