package com.futuredyme.Data.Generic.Services;


import com.futuredyme.Data.Generic.Interfaces.LongIdentifiable;
import com.futuredyme.Data.Generic.Interfaces.Nameable;
import com.futuredyme.Data.Generic.Scheduling.Work.Tasks.WorkTaskType;
import com.futuredyme.Data.Generic.Roles.Party.UserRole.UserRole;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.KnowledgeLevel;
import jakarta.persistence.*;

import java.util.*;

@Entity
@Table(name = "service_category")
public class ServiceCategory implements LongIdentifiable, Nameable {

    @Column(unique = true)
    String name;
    @Id
    @GeneratedValue
    private Long id;
    private String knowledgeDomainDescriptor;
    @OneToMany(mappedBy = "serviceCategory", cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private Collection<KnowledgeDomain> knowledgeDomains = new HashSet<>();
    private String knowledgeLevelDescriptor;
    @OneToMany(mappedBy = "serviceCategory", cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private Collection<KnowledgeLevel> knowledgeLevels = new HashSet<>();
    @OneToMany(mappedBy = "serviceCategory", cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private Collection<WorkTaskType> workTaskTypes = new ArrayList<>();

    @OneToMany(mappedBy = "serviceCategory", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<UserRole> userRoles = new LinkedHashSet<>();

    public Set<UserRole> getUserPartyRoles() {
        return userRoles;
    }

    public ServiceCategory setUserPartyRoles(Set<UserRole> userRoles) {
        this.userRoles = userRoles;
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

    public Long getId() {
        return id;
    }

    protected void setId(Long id) {
        this.id = id;
    }

    @PrePersist
    public void setGenericName() {
        if (name.isEmpty()) name = "unnamed service category";
    }

    public Collection<WorkTaskType> getServiceProductTypes() {
        return workTaskTypes;
    }

    protected void setServiceProductTypes(Collection<WorkTaskType> workTaskTypes) {
        this.workTaskTypes = workTaskTypes;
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
