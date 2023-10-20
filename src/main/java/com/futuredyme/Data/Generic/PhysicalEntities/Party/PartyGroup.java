package com.futuredyme.Data.Generic.PhysicalEntities.Party;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
public class PartyGroup extends Party {

    @ManyToMany(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.EAGER)
    private Set<Party> membersOfGroup = new HashSet<>();
    private GroupName groupName;
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private PartyGroupType partyGroupType;

    public PartyGroup() {
    }

    public PartyGroupType getPartyGroupType() {
        return partyGroupType;
    }

    public void setPartyGroupType(PartyGroupType partyGroupType) {
        this.partyGroupType = partyGroupType;
    }

    public Set<Party> getMembersOfGroup() {
        return membersOfGroup;
    }

    public void setMembersOfGroup(Set<Party> membersOfGroup) {
        this.membersOfGroup = membersOfGroup;
    }

    public boolean addParty(Party party) {
        return membersOfGroup.add(party);
    }

    public boolean removeParty(Party party) {
        return membersOfGroup.remove(party);
    }

    public GroupName getGroupName() {
        return groupName;
    }

    public void setGroupName(GroupName groupName) {
        this.groupName = groupName;
    }
    
    public String getName() {
        return groupName.getGroupName();
    }
    
    public void setName(String name) {
        groupName.setGroupName(name);
    }
}
