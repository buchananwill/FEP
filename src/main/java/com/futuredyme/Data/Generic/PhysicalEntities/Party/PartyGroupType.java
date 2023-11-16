package com.futuredyme.Data.Generic.PhysicalEntities.Party;


import jakarta.persistence.*;

import java.util.*;

@Entity
public class PartyGroupType {
    
    @Column(unique = true)
    String name = "";
    @OneToMany(mappedBy = "partyGroupType", fetch = FetchType.LAZY)
    Set<PartyGroup> partyGroupsOfType = new HashSet<>();
    @Id
    @GeneratedValue
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    private PartyGroupType parentType;

    @OneToMany(fetch = FetchType.LAZY)
    private List<PartyGroupType> childTypes = new ArrayList<>();

    public PartyGroupType() {
    }

    public PartyGroupType(String name) {
        this.name = name;
    }

    public PartyGroupType(String name, PartyGroupType parentType) {
        this.name = name;
        this.parentType = parentType;
    }

    public Set<PartyGroup> getPartyGroupsOfType() {
        return partyGroupsOfType;
    }

    public void setPartyGroupsOfType(Set<PartyGroup> partyGroupsOfType) {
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
    public int hashCode() {
        if (id != null)
            return Objects.hash(id);
        else return Objects.hash(name);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PartyGroupType that)) return false;
        if (id != null && that.getId() != null)
            return Objects.equals(id, that.getId());
        else return Objects.equals(name, that.getName());
    }

    @Override
    public String toString() {
        return "PartyGroupType{" +
                "'" + name + '\'' +
                '}';
    }

    public PartyGroupType getParentType() {
        return parentType;
    }

    public List<PartyGroupType> getChildTypes() {
        return childTypes;
    }
}
