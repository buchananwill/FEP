package com.futuredyme.Sandbox.JuddGenerators;

import com.futuredyme.GenericData.PhysicalEntities.Party.Organization;
import com.futuredyme.GenericData.PhysicalEntities.Party.Person;
import com.futuredyme.GenericData.PhysicalEntities.RoleRelationships.PartyRoleRelationship;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ProviderRole;

import java.util.ArrayList;
import java.util.List;

public class DepartmentInitContainer {

//    List of Persons - the teachers
    private final List<Person> teachers = new ArrayList<>();

//     Departments - PartyGroup
    private final Organization department;

//     List of PartyRoleInstances
//        1. Provider (Teacher)
//        2. Provider (Subject Department)
//        3. Provider (Employer)
    private final List<ProviderRole> partyRoles = new ArrayList<>();

    //     List of PartyRoleRelationships
//        1. DirectionalRelationship (Employer)
    private final List<PartyRoleRelationship> employmentRelationships = new ArrayList<>();

    public DepartmentInitContainer(Organization department) {
        this.department = department;
    }

    public List<Person> getTeachers() {
        return teachers;
    }


    public Organization getDepartment() {
        return department;
    }

    public List<PartyRoleRelationship> getEmploymentRelationships() {
        return employmentRelationships;
    }

    public List<ProviderRole> getPartyRoles() {
        return partyRoles;
    }
}
