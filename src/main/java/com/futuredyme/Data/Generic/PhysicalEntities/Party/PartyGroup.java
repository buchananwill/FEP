package com.futuredyme.Data.Generic.PhysicalEntities.Party;

import com.futuredyme.Data.Generic.PhysicalEntities.CircularHierarchyException;
import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public class PartyGroup extends Party {

    // TODO Remove this collection field, and create an external container/DTO class to collect the group with the membership relationships.
    @ManyToMany(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private Set<Party> membersOfGroup = new HashSet<>();
    private String groupName;
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private PartyGroupType partyGroupType;

    public PartyGroup() {
    }

    public PartyGroupType getPartyGroupType() {
        return partyGroupType;
    }

    public PartyGroup setPartyGroupType(PartyGroupType partyGroupType) {
        this.partyGroupType = partyGroupType;
        return this;
    }

    public Set<Party> getMembersOfGroup() {
        return membersOfGroup;
    }

    public void setMembersOfGroup(Set<Party> membersOfGroup) {
        membersOfGroup.forEach(party -> {
            if (party instanceof PartyGroup childGroup) {
                Set<Party> membersIncludingChildren = childGroup.getMembersIncludingChildren();
                if (membersIncludingChildren.contains(this))
                    throw new CircularHierarchyException("Circular hierarchy: " + this + " already child of " + childGroup);
            }
        });
        this.membersOfGroup = membersOfGroup;
    }

    public Set<Party> getMembersIncludingChildren() {
        Set<Party> parties = new HashSet<>(getMembersOfGroup());
        getMembersOfGroup().forEach(party -> {
            if (party instanceof PartyGroup childGroup) {
                parties.addAll(childGroup.getMembersIncludingChildren());
            }
        });
        return parties;
    }

    public boolean addParty(Party party) {
        return membersOfGroup.add(party);
    }

    public boolean removeParty(Party party) {
        return membersOfGroup.remove(party);
    }

    public String getName() {
        return groupName;
    }
    
    public PartyGroup setName(String name) {
        this.groupName = name;
        return this;
    }
}
