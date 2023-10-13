package com.futuredyme.Data.Generic.Party.Role.Transactional;

import com.futuredyme.Data.Generic.Party.Role.ContextualRole;
import com.futuredyme.Data.Generic.Party.Type.GroupOfParties;
import com.futuredyme.Data.Generic.Party.Type.Party;
import jakarta.persistence.*;

import java.util.Set;

@Entity
public class GroupLeader extends ContextualRole {

    @OneToOne
    private Party leader;
    @OneToMany
    private Set<GroupOfParties> group;

    public Integer getGroupLeaderId() {
        return contextualRoleId;
    }

    public void setGroupLeaderId(Integer groupLeaderId) {
        this.contextualRoleId = groupLeaderId;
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
