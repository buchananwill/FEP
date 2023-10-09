package com.futuredyme.Data.Generic.Party.Role;

import com.futuredyme.Data.Generic.Party.Type.GroupOfParties;
import com.futuredyme.Data.Generic.Party.Type.Party;
import jakarta.persistence.*;

import java.util.Set;

@Entity
public class GroupLeader extends DeclarativeRole {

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
