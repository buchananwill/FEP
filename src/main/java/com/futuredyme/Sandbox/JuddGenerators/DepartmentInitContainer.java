package com.futuredyme.Sandbox.JuddGenerators;

import com.futuredyme.Generic.Data.Party.Organization;
import com.futuredyme.Generic.Data.Party.Person;
import com.futuredyme.Generic.Data.Roles.Role;
import com.futuredyme.Generic.PhysicalEntities.RoleRelationships.PartyRoleRelationship;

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
    private final List<Role> partyRoles = new ArrayList<Role>();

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

    public List<Role> getPartyRoles() {
        return partyRoles;
    }
}
