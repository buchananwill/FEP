package com.futuredyme.Entities.ServiceCategory;


import com.futuredyme.Dto.Generic.Primary.ServiceCategoryDto;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Interfaces.Nameable;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeLevel;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.util.*;

@Entity
@Table(name = "service_category")
@Audited
public class ServiceCategory implements LongIdentifiable, Nameable, SelfSerializing<ServiceCategory, ServiceCategoryDto, Long> {

    @Column(unique = true)
    String name;
    @Id
    @GeneratedValue
    private Long id;
    private String knowledgeLevelDescriptor;
    @OneToMany(mappedBy = "serviceCategory", cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private Collection<KnowledgeLevel> knowledgeLevels = new HashSet<>();

    @OneToMany(mappedBy = "serviceCategory", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<UserRole> userRoles = new LinkedHashSet<>();

    public Set<UserRole> getUserRoles() {
        return userRoles;
    }

    protected ServiceCategory() {
    }

    public ServiceCategory(String name) {
        this.name = name;
    }

    private ServiceCategory(Builder builder) {
        setName(builder.getName());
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

    public String getKnowledgeLevelDescriptor() {
        return knowledgeLevelDescriptor;
    }

    public void setKnowledgeLevelDescriptor(String knowledgeLevelDescriptor) {
        this.knowledgeLevelDescriptor = knowledgeLevelDescriptor;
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



    public Collection<KnowledgeLevel> getKnowledgeLevels() {
        return knowledgeLevels;
    }

    protected void setKnowledgeLevels(Collection<KnowledgeLevel> knowledgeLevels) {
        this.knowledgeLevels = knowledgeLevels;
    }


    public ServiceCategory(String name, String knowledgeLevelDescriptor) {
        this.name = name;
        this.knowledgeLevelDescriptor = knowledgeLevelDescriptor;
    }

    @Override
    public ServiceCategoryDto convertToDto() {
        List<Long> knowledgeLevelIdList = getKnowledgeLevels().stream().map(KnowledgeLevel::getId).toList();
        return new ServiceCategoryDto(
                this.getId(),
                this.getName(),
                getKnowledgeLevelDescriptor(),
                knowledgeLevelIdList
        );
    }

    public static class Builder{
        private String name = null;
        private String knowledgeLevelDescriptor;

        public Builder() {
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
