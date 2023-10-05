package com.futuredyme.Data.Party.Type;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
public class GroupOfParties extends Party {

    @ManyToMany(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    Set<Party> membersOfGroup = new HashSet<>();
    GroupName groupName;
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private Party groupLeader;

    public GroupOfParties() {
    }
    
    public Party getGroupLeader() {
        return groupLeader;
    }
    
    public void setGroupLeader(Party groupLeader) {
        this.groupLeader = groupLeader;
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
