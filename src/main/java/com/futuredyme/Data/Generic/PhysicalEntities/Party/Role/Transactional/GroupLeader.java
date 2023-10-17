package com.futuredyme.Data.Generic.PhysicalEntities.Party.Role.Transactional;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.Role.ContextualRole;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.PartyGroup;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Party;
import jakarta.persistence.*;

import java.util.Set;

@Entity
public class GroupLeader extends ContextualRole {

    @OneToOne
    private Party leader;
    @OneToMany
    private Set<PartyGroup> group;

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

    public Set<PartyGroup> getGroup() {
        return group;
    }

    public void setGroup(Set<PartyGroup> group) {
        this.group = group;
    }
}
