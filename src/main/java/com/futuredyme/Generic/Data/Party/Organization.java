package com.futuredyme.Generic.Data.Party;

import com.futuredyme.Generic.MetaData.Types.OrganizationType;
import com.futuredyme.Generic.MetaData.Relationships.PartyRelationship;
import com.futuredyme.Generic.MetaData.Types.PartyRelationshipType;
import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;

@Entity
@Table(name = "organization")
@Inheritance(strategy = InheritanceType.JOINED)
public class Organization extends Party {
    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "parent_organization_id")
    private Organization parentOrganization;

    public static final String ORGANIZATION = "Organization";
    @Transient
    private PartyRelationshipType membershipRelationshipType = null;
    @OneToMany(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY, mappedBy = "toParty")
    private List<PartyRelationship> partyRelationships = new ArrayList<>();

    // Todo: include in group characteristic join list?
    private String name;

    @Override
    public String getPartyType() {
        return ORGANIZATION;
    }

    // Todo: replace this with a OneToMany "PartyGroupCharacteristics" collection, with the intersection entity providing a common table, or table_per_class for various characteristics of groups.
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    private OrganizationType organizationType;

    public Organization getParentOrganization() {
        return parentOrganization;
    }

    public void setParentOrganization(Organization parentOrganization) {
        this.parentOrganization = parentOrganization;
    }

    public Organization() {
    }

    /**
     * Use this constructor if the "membership" type already exists in the database.
     * */
    public Organization(@NotNull PartyRelationshipType membershipRelationshipType, String name, OrganizationType organizationType) {
        this.membershipRelationshipType = membershipRelationshipType;
        this.name = name;
        this.organizationType = organizationType;
    }

    /**
     * Use this constructor in a database initialisation scenario.
     * */
    public Organization(String name) {
        this.name = name;
    }

    public List<PartyRelationship> getPartyRelationships() {
        return partyRelationships;
    }

    public OrganizationType getPartyGroupType() {
        return organizationType;
    }

    public Organization setPartyGroupType(OrganizationType organizationType) {
        this.organizationType = organizationType;
        return this;
    }

    public Set<Party> getMembersOfGroup() {
        return partyRelationships.stream().filter(partyRelationship -> partyRelationship.getPartyRelationshipType().equals(membershipRelationshipType)).map(PartyRelationship::getToParty).collect(Collectors.toSet());
    }

//    public void setMembersOfGroup(Set<Party> membersOfGroup) {
//        membersOfGroup.forEach(party -> {
//            if (party instanceof PartyGroup childGroup) {
//                Set<Party> membersIncludingChildren = childGroup.getMembersIncludingChildren();
//                if (membersIncludingChildren.contains(this))
//                    throw new CircularHierarchyException("Circular hierarchy: " + this + " already child of " + childGroup);
//            }
//        });
//        this.membersOfGroup = membersOfGroup;
//    }

    public Set<Party> getMembersIncludingChildren() {
        Set<Party> parties = new HashSet<>(getMembersOfGroup());
        getMembersOfGroup().forEach(party -> {
            if (party instanceof Organization childGroup) {
                parties.addAll(childGroup.getMembersIncludingChildren());
            }
        });
        return parties;
    }

//    public boolean addParty(Party party) {
//        if (addGroupMember(party))
//            return membersOfGroup.add(party);
//        else return false;
//    }
//
//    public boolean removeParty(Party party) {
//        if (removeGroupMember(party))
//            return membersOfGroup.remove(party);
//        else return false;
//    }

    public boolean addGroupMember(Party party) {
        if (membershipRelationshipType == null) throw new IllegalArgumentException("Simple membership not supported by this group.");
        if (partyRelationships.stream().anyMatch(partyRelationship -> partyRelationship.getToParty().equals(party))) return false;
        PartyRelationship partyRelationship = new PartyRelationship(membershipRelationshipType.getName()).setPartyRelationshipType(this.membershipRelationshipType).setFromParty(this).setToParty(party);
        return partyRelationships.add(partyRelationship);
    }

    public boolean removeGroupMember(Party party) {
        if (membershipRelationshipType == null) throw new IllegalArgumentException("Simple membership not supported by this group.");
        Optional<PartyRelationship> any = partyRelationships.stream().filter(partyRelationship -> partyRelationship.getToParty().equals(party)).findAny();
        if (any.isPresent()) {
            partyRelationships.remove(any.get());
            return true;
        } else return false;
    }

    public String getName() {
        return name;
    }
    
    public Organization setName(String name) {
        this.name = name;
        return this;
    }
}
