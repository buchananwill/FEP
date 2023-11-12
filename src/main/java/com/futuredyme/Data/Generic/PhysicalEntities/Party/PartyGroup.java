package com.futuredyme.Data.Generic.PhysicalEntities.Party;

import com.futuredyme.Data.Generic.PhysicalEntities.CircularHierarchyException;
import com.futuredyme.Data.Generic.PhysicalEntities.PartyRelationships.PartyRelationship;
import com.futuredyme.Data.Generic.PhysicalEntities.PartyRelationships.PartyRelationshipType;
import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public class PartyGroup extends Party {

    @ManyToOne(fetch = FetchType.LAZY)
    private PartyRelationshipType membershipRelationshipType = null;

//    // TODO Remove this collection field, and create an external container/DTO class to collect the group with the membership relationships.
//    @ManyToMany(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
//    private Set<Party> membersOfGroup = new HashSet<>();

    public List<PartyRelationship> getGroupMembers() {
        return groupMembers;
    }

    @OneToMany(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    private List<PartyRelationship> groupMembers = new ArrayList<>();

    private String groupName;
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    private PartyGroupType partyGroupType;

    public PartyGroup() {
    }

    /**
     * Use this constructor if the "membership" type already exists in the database.
     * */
    public PartyGroup(@NotNull PartyRelationshipType membershipRelationshipType, String groupName, PartyGroupType partyGroupType) {
        this.membershipRelationshipType = membershipRelationshipType;
        this.groupName = groupName;
        this.partyGroupType = partyGroupType;
    }

    /**
     * Use this constructor in a database initialisation scenario.
     * */
    public PartyGroup(String groupName) {
        this.groupName = groupName;
    }

    public PartyGroupType getPartyGroupType() {
        return partyGroupType;
    }

    public PartyGroup setPartyGroupType(PartyGroupType partyGroupType) {
        this.partyGroupType = partyGroupType;
        return this;
    }

    public Set<Party> getMembersOfGroup() {
        return groupMembers.stream().map(PartyRelationship::getToParty).collect(Collectors.toSet());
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
            if (party instanceof PartyGroup childGroup) {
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
        if (groupMembers.stream().anyMatch(partyRelationship -> partyRelationship.getToParty().equals(party))) return false;
        PartyRelationship partyRelationship = new PartyRelationship(membershipRelationshipType.getName()).setPartyRelationshipType(this.membershipRelationshipType).setFromParty(this).setToParty(party);
        return groupMembers.add(partyRelationship);
    }

    public boolean removeGroupMember(Party party) {
        if (membershipRelationshipType == null) throw new IllegalArgumentException("Simple membership not supported by this group.");
        Optional<PartyRelationship> any = groupMembers.stream().filter(partyRelationship -> partyRelationship.getToParty().equals(party)).findAny();
        if (any.isPresent()) {
            groupMembers.remove(any.get());
            return true;
        } else return false;
    }

    public String getName() {
        return groupName;
    }
    
    public PartyGroup setName(String name) {
        this.groupName = name;
        return this;
    }
}
