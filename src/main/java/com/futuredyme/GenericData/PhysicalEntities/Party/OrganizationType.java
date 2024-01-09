package com.futuredyme.GenericData.PhysicalEntities.Party;


import jakarta.persistence.*;

import java.util.*;

@Entity
@Table(name = "party_group_type")
public class OrganizationType {
    
    @Column(unique = true)
    String name = "";
    @OneToMany(mappedBy = "organizationType", fetch = FetchType.LAZY)
    Set<Organization> partyGroupsOfType = new HashSet<>();
    @Id
    @GeneratedValue
    private Integer id;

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

    public Set<Organization> getPartyGroupsOfType() {
        return partyGroupsOfType;
    }

    public void setPartyGroupsOfType(Set<Organization> partyGroupsOfType) {
        this.partyGroupsOfType = partyGroupsOfType;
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
