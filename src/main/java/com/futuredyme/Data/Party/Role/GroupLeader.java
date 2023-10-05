package com.futuredyme.Data.Party.Role;

import com.futuredyme.Data.Party.Type.GroupOfParties;
import com.futuredyme.Data.Party.Type.Party;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;


public class GroupLeader extends RelationshipOriented{

    @Id
    @GeneratedValue
    private Integer groupLeaderId;


    private Party leader;

    private GroupOfParties group;
}
