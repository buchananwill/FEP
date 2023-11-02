package com.futuredyme.Sandbox;

public class StudentYearGroupInitContainer {
    /*



RoleType e.g.: Education Role Type, Pastoral Care Role Type

StudentGroup = PartyGroupType

Party Relationship:
Year Group Membership
From = PartyGroup
To = Party

Roles Performed by Student Group Instances:

Form Group: Provider [Pastoral Care as ServiceProductCategory]
Tutor Group: Provider [Secondary School Teaching as Service Product Category]

Relationship Party Role Type: Service Provision [Pastoral Care], [Teaching]

***
    public void addPartyRoleInstance(PartyRole entry, ServiceProductGroup serviceProductGroup) {
//        this.personAcademicLevelMap.put(entry, serviceProductGroup);

// The Person should have a Membership relationship with a PartyGroup of StudentYearCohort

// The Student Role should have a Service Provision Relationship with the Static YearGroupLevel PartyGroup that they currently align with.

// at the turnover of each year, every Student Role associated with a person in that StudentYearCohort ends its Relationship with that YearGroupLevel, and forms a Relationship with the next one up.

// Get the appropriate Year Group. PartyGroupType of YearGroup should be sub type of StudentGroup
        PartyGroup yearGroup = academicLevelYearGroupMap.computeIfAbsent(serviceProductGroup, k -> new PartyGroup()
                .setPartyGroupType(this.yearGroup)
                .setName(serviceProductGroup.getGroupName()));

        // Not all groups have "members". "Membership" doesn't give enough information about the basis of the relationship.
        // Replace this naive nesting approach with Relationship-as-first-class-citizen, so capture data about:
        // - Employment, Pastoral organisation groups, Academic organisation groups, and so on.
        // Think about not just what kinds of groups a school has, but also kinds of relationships are formed with those groups.

// Instead of adding the person to the group, the person (or Role) is passed as a argument to a "Form Relationship" method, which returns a Relationship of the appropriate type.
        yearGroup.addParty(entry);

    }
***

    * */
}
