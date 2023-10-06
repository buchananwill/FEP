package com.futuredyme.Data.Party.Role;

import com.futuredyme.Data.Party.Type.GroupOfParties;
import com.futuredyme.Data.Party.Type.Party;
import jakarta.persistence.*;

import java.util.Set;

@Entity
public class GroupLeader extends RelationshipOriented{

    @Id
    @GeneratedValue
    private Integer groupLeaderId;
    @OneToOne
    private Party leader;
    @OneToMany
    private Set<GroupOfParties> group;

    public Integer getGroupLeaderId() {
        return groupLeaderId;
    }

    public void setGroupLeaderId(Integer groupLeaderId) {
        this.groupLeaderId = groupLeaderId;
    }

    public Party getLeader() {
        return leader;
    }

    public void setLeader(Party leader) {
        this.leader = leader;
    }

    public Set<GroupOfParties> getGroup() {
        return group;
    }

    public void setGroup(Set<GroupOfParties> group) {
        this.group = group;
    }
}
