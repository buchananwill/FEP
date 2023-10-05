package com.futuredyme.Data.Party.Type;

import jakarta.persistence.Embeddable;

@Embeddable
public class GroupName {

    String groupName;

    public GroupName() {
    }

    public void setGroupName(String groupName) {
        this.groupName = groupName;
    }

    public String getGroupName() {
        return groupName;
    }
}
