package com.futuredyme.Data.Generic.Services;

import com.futuredyme.Data.Generic.PhysicalEntities.CircularHierarchyException;
import com.futuredyme.Data.Generic.Scheduling.EntityGraphNames;
import jakarta.persistence.*;
import org.hibernate.Session;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;


@NamedEntityGraph(
        name = EntityGraphNames.SERVICE_PRODUCT_TYPE,
        attributeNodes = {
                @NamedAttributeNode(value = "name"),
                @NamedAttributeNode(value = "id"),
                @NamedAttributeNode(
                        value = "serviceCategory", subgraph = "serviceCategory.subgraph")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "serviceCategory.subgraph",
                        type = ServiceCategory.class,
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "name"),
                                @NamedAttributeNode(value = "serviceCategoryType")
                        }
                )
        }
)
@Entity
@Table(name = "service_product_type", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"name", "service_category_id"})
})
@NamedQueries({
        @NamedQuery(
                name = "ServiceProductType.findByServiceCategoryTypeName",
                query = "select s from ServiceProductType s " +
                        "join s.serviceCategory as sc " +
                        "join sc.serviceCategoryType as sct " +
                        "where sct.name = :name")
})

public class ServiceProductType {

    String name;
    @Id
    @GeneratedValue
    @Column(name = "id")
    private Integer id;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "service_category_id")
    private ServiceCategory serviceCategory;
    @OneToMany(mappedBy = "ancestor", cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    private Set<ServiceProductTypeClosure> serviceProductTypeClosuresAsAncestor = new HashSet<>();
    @OneToMany(mappedBy = "descendant", cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    private Set<ServiceProductTypeClosure> serviceProductTypeClosuresAsDescendant = new HashSet<>();

    protected ServiceProductType() {
    }

    private ServiceProductType(Builder builder) {
        serviceCategory = builder.serviceCategory != null ? builder.serviceCategory : builder.parentType.getServiceCategory();
        name = builder.name != null ? builder.name : this.serviceCategory.getName();
    }

    public Set<ServiceProductTypeClosure> getServiceProductTypeClosuresAsAncestor() {
        return serviceProductTypeClosuresAsAncestor;
    }

    public Set<ServiceProductTypeClosure> getServiceProductTypeClosuresAsDescendant() {
        return serviceProductTypeClosuresAsDescendant;
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, serviceCategory);
    }

    public void setParentType(ServiceProductType parentType) {
        Set<ServiceProductType> allParents = parentType.getAllParentTypes();
        if (allParents.contains(this))
            throw new CircularHierarchyException("Circular hierarchy detected: " + this + " is already parent of " + parentType);

        cascadeParentClosures(parentType);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServiceProductType that)) return false;
        return Objects.equals(name, that.getName()) && Objects.equals(serviceCategory, that.getServiceCategory());
    }

    public ServiceCategory getServiceCategory() {
        return serviceCategory;
    }

    @Override
    public String toString() {
        return "ServiceProductType{" + " " + getName() + "}";
    }

    public void setServiceCategory(ServiceCategory serviceCategory) {
        this.serviceCategory = serviceCategory;
    }

    public Integer getId() {
        return id;
    }

    private void cascadeParentClosures(ServiceProductType parentType) {
        // Closure relationship mapping
        ServiceProductType nextParent = parentType;
        ServiceProductType previousParent = null;
        int depth = 1;
        while (nextParent != previousParent) {
            previousParent = nextParent;
            ServiceProductTypeClosure serviceProductTypeClosure = new ServiceProductTypeClosure(nextParent, this, depth);

            serviceProductTypeClosuresAsDescendant.add(serviceProductTypeClosure);
            nextParent.serviceProductTypeClosuresAsAncestor.add(serviceProductTypeClosure);
            nextParent = nextParent.getParentType();
            depth++;
        }

    }

    public static class Builder {
        private final Session session;
        private ServiceProductType parentType = null;
        private String name = null;
        private ServiceCategory serviceCategory = null;

        public Builder(Session session) {
            this.session = session;
        }

        public ServiceProductType.Builder setParentType(ServiceProductType parentType) {
            this.parentType = parentType;
            return this;
        }

        public ServiceProductType.Builder setName(String name) {
            this.name = name;
            return this;
        }

        public ServiceProductType build() {
            if (serviceCategory == null && parentType == null)
                throw new IllegalArgumentException("No Service Product Category or Parent Type Supplied" + this);

            ServiceProductType serviceProductType = new ServiceProductType(this);
            session.persist(serviceProductType);

            ServiceProductTypeClosure serviceProductTypeClosure = new ServiceProductTypeClosure(serviceProductType, serviceProductType, 0);
            serviceProductType.serviceProductTypeClosuresAsAncestor.add(serviceProductTypeClosure);
            serviceProductType.serviceProductTypeClosuresAsDescendant.add(serviceProductTypeClosure);

            if (parentType != null) {
                serviceProductType.setParentType(parentType);
            }


            return serviceProductType;
        }

        public ServiceProductType.Builder setServiceProductCategory(ServiceCategory serviceCategory) {
            this.serviceCategory = serviceCategory;
            return this;
        }
    }

    public ServiceProductType getParentType() {
        return serviceProductTypeClosuresAsDescendant.stream().filter(productTypeClosure -> productTypeClosure.getDescendant().equals(this) && productTypeClosure.getDepth() == 1).map(ServiceProductTypeClosure::getAncestor).findFirst().orElse(this);
    }

    public Set<ServiceProductType> getAllParentTypes() {
        return serviceProductTypeClosuresAsDescendant.stream().filter(serviceProductTypeClosure -> serviceProductTypeClosure.getDepth() > 0).map(ServiceProductTypeClosure::getAncestor).collect(Collectors.toSet());
    }


    public String getName() {
        return name;
    }

    public void setName(String curriculumDescription) {
        this.name = curriculumDescription;
    }


}
