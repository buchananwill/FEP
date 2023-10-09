package com.futuredyme.Data.Generic.Party.Type;

import jakarta.persistence.Embeddable;

@Embeddable
public class GroupName {

    String groupName;

    public GroupName() {
    }

    public GroupName(String groupName) {
        this.groupName = groupName;
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public String getGroupName() {
        return groupName;
    }
}
