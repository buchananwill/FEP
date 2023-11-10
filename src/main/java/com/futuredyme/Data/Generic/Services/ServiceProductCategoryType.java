package com.futuredyme.Data.Generic.Services;


import com.futuredyme.Data.Generic.PhysicalEntities.CircularHierarchyException;
import jakarta.persistence.*;
import org.hibernate.Session;

import java.util.*;

@Entity
public class ServiceProductCategoryType {

    @Column(unique = true)
    String name = "";
    @OneToMany(mappedBy = "serviceProductCategoryType")
    Set<ServiceProductCategory> serviceProductCategoryInstances = new HashSet<>();
    @Id
    @GeneratedValue
    private Long serviceProductCategoryTypeId;

    @ManyToMany(mappedBy = "service_product_category_type_closure")
    private Set<ServiceProductCategoryTypeClosure> serviceProductCategoryTypeClosures = new HashSet<>();

    protected ServiceProductCategoryType() {
    }



    /**
     * All non-basic type arguments must be persisted entities to avoid unpredictable hash behaviour.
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
        return serviceProductCategoryTypeClosures.stream().filter(serviceProductCategoryTypeClosure -> serviceProductCategoryTypeClosure.getDescendant().equals(this) && serviceProductCategoryTypeClosure.getDepth() == 1).map(ServiceProductCategoryTypeClosure::getAncestor).findFirst().orElse(null);
    }

    public void setParentType(ServiceProductCategoryType parentType, Session session) {
        Set<ServiceProductCategoryType> allParents = parentType.getAllParentTypes();
        if (allParents.contains(this))
            throw new CircularHierarchyException("Circular hierarchy detected: " + this + " is already parent of " + parentType);

        cascadeParentClosures(parentType, session);
    }

    private void cascadeParentClosures(ServiceProductCategoryType parentType, Session session) {
        // Closure relationship mapping
        ServiceProductCategoryType nextParent = parentType;
        int depth = 1;
        while (nextParent != null) {
            ServiceProductCategoryTypeClosure serviceProductCategoryTypeClosure = new ServiceProductCategoryTypeClosure(nextParent, this, depth);
            session.persist(serviceProductCategoryTypeClosure);

            serviceProductCategoryTypeClosures.add(serviceProductCategoryTypeClosure);
            nextParent.serviceProductCategoryTypeClosures.add(serviceProductCategoryTypeClosure);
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

    public Long getServiceProductCategoryTypeId() {
        return serviceProductCategoryTypeId;
    }

    public void setServiceProductCategoryTypeId(Long conceptualAssetTypeId) {
        this.serviceProductCategoryTypeId = conceptualAssetTypeId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;

    }

    public List<ServiceProductCategoryType> getAllDescendants() {
        return serviceProductCategoryTypeClosures.stream().filter(serviceProductCategoryTypeClosure -> serviceProductCategoryTypeClosure.getAncestor().equals(this) && serviceProductCategoryTypeClosure.getDepth() > 0).map(ServiceProductCategoryTypeClosure::getDescendant).toList();
    }

    @PrePersist
    public void setGenericName() {
        if (name.isEmpty()) name = "unnamed conceptual asset type";
    }

    @Override
    public int hashCode() {
        if (serviceProductCategoryTypeId != null) return Objects.hash(serviceProductCategoryTypeId);
        else return Objects.hash(name);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServiceProductCategoryType that)) return false;
        if (serviceProductCategoryTypeId != null && that.serviceProductCategoryTypeId != null)
            return Objects.equals(serviceProductCategoryTypeId, that.serviceProductCategoryTypeId);
        else return Objects.equals(name, that.name);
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
            session.persist(serviceProductCategoryTypeClosure);
            serviceProductCategoryType.serviceProductCategoryTypeClosures.add(serviceProductCategoryTypeClosure);

            if (parentType != null) {
                serviceProductCategoryType.cascadeParentClosures(parentType, session);
            }

            return serviceProductCategoryType;
        }
    }

}
