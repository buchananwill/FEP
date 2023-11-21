package com.futuredyme.Data.Generic.Services;


import com.futuredyme.Data.Generic.Interfaces.IntegerIdentifiable;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import jakarta.persistence.*;
import org.hibernate.Session;

import java.util.*;

@Entity
public class ServiceCategory implements IntegerIdentifiable {

    @Column(unique = true)
    String name = "";
    @Id
    @GeneratedValue
    private Integer id;
    private String knowledgeDomainDescriptor;
    private String knowledgeLevelDescriptor;
    @OneToMany(mappedBy = "serviceCategory")
    private Collection<ServiceProductType> serviceProductType;
    protected ServiceCategory() {
    }

    /**
     * Constructor must remain private and be accessed via the Builder, to ensure identity can be coupled to the persistence context.
     */
    private ServiceCategory(Builder builder) {
        setName(builder.getName());
        setKnowledgeDomainDescriptor(builder.getKnowledgeDomainDescriptor());
        setKnowledgeLevelDescriptor(builder.getKnowledgeLevelDescriptor());
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServiceCategory that)) return false;
        return Objects.equals(name, that.getName());
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;

    }

    @Override
    public String toString() {
        return "ServiceCategory{" + "'" + name + '\'' + '}';
    }

    public String getKnowledgeDomainDescriptor() {
        return knowledgeDomainDescriptor;
    }

    public void setKnowledgeDomainDescriptor(String knowledgeDomainDescriptor) {
        this.knowledgeDomainDescriptor = knowledgeDomainDescriptor;
    }

    public String getKnowledgeLevelDescriptor() {
        return knowledgeLevelDescriptor;
    }

    public void setKnowledgeLevelDescriptor(String knowledgeLevelDescriptor) {
        this.knowledgeLevelDescriptor = knowledgeLevelDescriptor;
    }

    public void setServiceProductCategoryInstances(Set<KnowledgeDomain> conceptualAssetsOfType) {
    }

    public Integer getId() {
        return id;
    }

    @PrePersist
    public void setGenericName() {
        if (name.isEmpty()) name = "unnamed conceptual asset type";
    }

    public Collection<ServiceProductType> getServiceProductType() {
        return serviceProductType;
    }

    public void setServiceProductType(Collection<ServiceProductType> serviceProductType) {
        this.serviceProductType = serviceProductType;
    }

    public static class Builder{
        private final Session session;
        private String name = null;
        private String knowledgeDomainDescriptor;
        private String knowledgeLevelDescriptor;

        public Builder(Session session) {
            this.session = session;
        }

        private String getKnowledgeDomainDescriptor() {
            return knowledgeDomainDescriptor;
        }

        public Builder setKnowledgeDomainDescriptor(String knowledgeDomainDescriptor) {
            this.knowledgeDomainDescriptor = knowledgeDomainDescriptor;
            return this;
        }

        private String getKnowledgeLevelDescriptor() {
            return knowledgeLevelDescriptor;
        }

        public Builder setKnowledgeLevelDescriptor(String knowledgeLevelDescriptor) {
            this.knowledgeLevelDescriptor = knowledgeLevelDescriptor;
            return this;
        }

        public ServiceCategory build() {
            if (name == null) throw new IllegalArgumentException("No Name Supplied: " + this);

            ServiceCategory serviceCategory = new ServiceCategory(this);
            session.persist(serviceCategory);



            return serviceCategory;
        }

        private String getName() {
            return this.name;
        }

        public Builder setName(String name) {
            this.name = name;
            return this;
        }
    }
}
