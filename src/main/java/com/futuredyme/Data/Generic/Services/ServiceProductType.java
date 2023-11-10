package com.futuredyme.Data.Generic.Services;

import jakarta.persistence.*;
import org.hibernate.Session;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(uniqueConstraints = {@UniqueConstraint(columnNames = {"name", "product_category_id"})})
public class ServiceProductType {

    String name;
    @Id
    @GeneratedValue
    @Column(name = "service_product_type_id")
    private Long serviceProductTypeId;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "product_category_id")
    private ServiceProductCategory productCategory;
    @ManyToMany(mappedBy = "service_product_category_type_closure")
    private Set<ServiceProductTypeClosure> serviceProductTypeClosures = new HashSet<>();

    protected ServiceProductType() {
    }

    private ServiceProductType(String name, ServiceProductCategory productCategory) {
        setName(name);
        setProductCategory(productCategory);
    }

    public ServiceProductType(Builder builder) {
        name = builder.name;
        productCategory = builder.serviceProductCategory;
    }

    public Set<ServiceProductTypeClosure> getServiceProductTypeClosures() {
        return serviceProductTypeClosures;
    }

    public ServiceProductCategory getProductCategory() {
        return productCategory;
    }

    public void setProductCategory(ServiceProductCategory serviceProductCategory) {
        this.productCategory = serviceProductCategory;
    }

    private void cascadeParentClosures(ServiceProductType parentType, Session session) {
        // Closure relationship mapping
        ServiceProductType nextParent = parentType;
        int depth = 1;
        while (nextParent != null) {
            ServiceProductTypeClosure serviceProductTypeClosure = new ServiceProductTypeClosure(nextParent, this, depth);
            session.persist(serviceProductTypeClosure);

            serviceProductTypeClosures.add(serviceProductTypeClosure);
            nextParent.serviceProductTypeClosures.add(serviceProductTypeClosure);
            nextParent = nextParent.getParentType();
            depth++;
        }
    }

    public ServiceProductType getParentType() {
        return serviceProductTypeClosures.stream().filter(productTypeClosure -> productTypeClosure.getDescendant().equals(this) && productTypeClosure.getDepth() == 1).map(ServiceProductTypeClosure::getAncestor).findFirst().orElse(null);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productCategory, name);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (ServiceProductType) obj;
        return Objects.equals(this.productCategory, that.productCategory) && Objects.equals(this.name, that.name);
    }

    @Override
    public String toString() {
        return productCategory.toString() + " " + getName();
    }

    public String getName() {
        return name;
    }

    public void setName(String curriculumDescription) {
        this.name = curriculumDescription;
    }

    public Long getServiceProductTypeId() {
        return serviceProductTypeId;
    }

    public void setServiceProductTypeId(Long serviceProductTypeId) {
        this.serviceProductTypeId = serviceProductTypeId;
    }

    public static class Builder{
        private final Session session;
        private ServiceProductType parentType = null;
        private String name = null;
        private ServiceProductCategory serviceProductCategory = null;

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
            if (name == null) throw new IllegalArgumentException("No Name Supplied: " + this);
            if (serviceProductCategory == null) throw new IllegalArgumentException("No Service Product Category Supplied" + this);

            ServiceProductType serviceProductType = new ServiceProductType(this);
            session.persist(serviceProductType);

            ServiceProductTypeClosure serviceProductTypeClosure = new ServiceProductTypeClosure(serviceProductType, serviceProductType, 0);
            session.persist(serviceProductTypeClosure);
            serviceProductType.serviceProductTypeClosures.add(serviceProductTypeClosure);

            if (parentType != null) {
                serviceProductType.cascadeParentClosures(parentType, session);
            }

            return serviceProductType;
        }

        public ServiceProductType.Builder setServiceProductCategory(ServiceProductCategory serviceProductCategory) {
            this.serviceProductCategory = serviceProductCategory;
            return this;
        }
    }

}
