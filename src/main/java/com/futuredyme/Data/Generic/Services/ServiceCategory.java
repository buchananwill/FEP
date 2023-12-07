package com.futuredyme.Data.Generic.Services;


import com.futuredyme.Data.Generic.Interfaces.IntegerIdentifiable;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ProviderPartyRole;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import jakarta.persistence.*;
import org.hibernate.Session;

import java.util.*;

@Entity
@Table(name = "service_category")
public class ServiceCategory implements IntegerIdentifiable {

    @Column(unique = true)
    String name;
    @Id
    @GeneratedValue
    private Integer id;
    private String knowledgeDomainDescriptor;
    @OneToMany(mappedBy = "serviceCategory", cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private Collection<KnowledgeDomain> knowledgeDomains = new HashSet<>();
    private String knowledgeLevelDescriptor;
    @OneToMany(mappedBy = "serviceCategory", cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private Collection<KnowledgeLevel> knowledgeLevels = new HashSet<>();
    @OneToMany(mappedBy = "serviceCategory", cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private Collection<ServiceProductType> serviceProductTypes = new HashSet<>();

    @OneToMany(mappedBy = "serviceCategory", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<UserPartyRole> userPartyRoles = new LinkedHashSet<>();

    public Set<UserPartyRole> getUserPartyRoles() {
        return userPartyRoles;
    }

    public ServiceCategory setUserPartyRoles(Set<UserPartyRole> userPartyRoles) {
        this.userPartyRoles = userPartyRoles;
        return this;
    }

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
        if (name.isEmpty()) name = "unnamed service category";
    }

    public Collection<ServiceProductType> getServiceProductTypes() {
        return serviceProductTypes;
    }

    protected void setServiceProductTypes(Collection<ServiceProductType> serviceProductTypes) {
        this.serviceProductTypes = serviceProductTypes;
    }

    public Collection<KnowledgeLevel> getKnowledgeLevels() {
        return knowledgeLevels;
    }

    protected void setKnowledgeLevels(Collection<KnowledgeLevel> knowledgeLevels) {
        this.knowledgeLevels = knowledgeLevels;
    }

    public Collection<KnowledgeDomain> getKnowledgeDomains() {
        return knowledgeDomains;
    }

    protected void setKnowledgeDomains(Collection<KnowledgeDomain> knowledgeDomains) {
        this.knowledgeDomains = knowledgeDomains;
    }

    public static class Builder{
        private String name = null;
        private String knowledgeDomainDescriptor;
        private String knowledgeLevelDescriptor;

        public Builder() {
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
