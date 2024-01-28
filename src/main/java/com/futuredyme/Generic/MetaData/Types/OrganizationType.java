package com.futuredyme.Generic.MetaData.Types;


import com.futuredyme.Generic.Data.Party.Organization;
import jakarta.persistence.*;

import java.util.*;

@Entity

@Table(name = "organization_type")
public class OrganizationType {
    
    @Column(unique = true)
    String name = "";
    @OneToMany(mappedBy = "organizationType", fetch = FetchType.LAZY)
    Set<Organization> organizationSet = new HashSet<>();
    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    private OrganizationType parentType;

    @OneToMany(fetch = FetchType.LAZY)
    private List<OrganizationType> childTypes = new ArrayList<>();

    public OrganizationType() {
    }

    public OrganizationType(String name) {
        this.name = name;
    }

    public OrganizationType(String name, OrganizationType parentType) {
        this.name = name;
        this.parentType = parentType;
    }

    public Set<Organization> getOrganizationSet() {
        return organizationSet;
    }

    public void setOrganizationSet(Set<Organization> organizationSet) {
        this.organizationSet = organizationSet;
    }

    public Long getId() {
        return id;
    }


    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;

    }

    @PrePersist
    public void setGenericName() {
        if (name.isEmpty()) name = "unnamed party group type";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof OrganizationType that)) return false;
        return Objects.equals(name, that.getName());
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

    @Override
    public String toString() {
        return "PartyGroupType{" +
                "'" + name + '\'' +
                '}';
    }

    public OrganizationType getParentType() {
        return parentType;
    }

    public List<OrganizationType> getChildTypes() {
        return childTypes;
    }
}
