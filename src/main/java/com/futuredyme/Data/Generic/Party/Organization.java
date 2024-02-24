package com.futuredyme.Data.Generic.Party;

import com.futuredyme.Data.Generic.MetaData.PartyRelationships.PartyRelationship;
import com.futuredyme.Data.Generic.MetaData.PartyRelationships.PartyRelationshipType;
import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;

@Entity
@Table(name = "organization")
@Inheritance(strategy = InheritanceType.JOINED)
public class Organization extends Party {

    public static final String ORGANIZATION = "Organization";
    @Transient
    private PartyRelationshipType membershipRelationshipType = null;

    // Todo: include in group characteristic join list?
    private String name;

    @Override
    public String getPartyType() {
        return ORGANIZATION;
    }

    // Todo: replace this with a OneToMany "PartyGroupCharacteristics" collection, with the intersection entity providing a common table, or table_per_class for various characteristics of groups.
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    private OrganizationType organizationType;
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

    public OrganizationType getPartyGroupType() {
        return organizationType;
    }

    public Organization setPartyGroupType(OrganizationType organizationType) {
        this.organizationType = organizationType;
        return this;
    }

    public Set<Party> getMembersOfGroup() {
        return getClosuresAsParent().stream().filter(partyRelationship -> partyRelationship.getPartyRelationshipType().equals(membershipRelationshipType)).map(PartyRelationship::getChild).collect(Collectors.toSet());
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

    public void addGroupMember(Party party) {
        if (membershipRelationshipType == null) throw new IllegalArgumentException("Simple membership not supported by this group.");
        PartyRelationship partyRelationship = party.attachToClosure(this, 1);
        partyRelationship.setPartyRelationshipType(this.membershipRelationshipType);
        party.addClosure(partyRelationship);

    }

    public String getName() {
        return name;
    }
    
    public Organization setName(String name) {
        this.name = name;
        return this;
    }
}
