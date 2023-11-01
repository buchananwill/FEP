package com.futuredyme.Sandbox;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.PartyGroup;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.PartyRole;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import com.futuredyme.Data.Generic.PhysicalEntities.Relationships.PartyRoleRelationship;

import java.util.ArrayList;
import java.util.List;

public class DepartmentDTO {

//    List of Persons - the teachers
    private final List<Person> teachers = new ArrayList<>();

//     Departments - PartyGroup
    private final PartyGroup department;

//     List of PartyRoleInstances
//        1. Provider (Teacher)
//        2. Provider (Subject Department)
//        3. Provider (Employer)
    private final List<PartyRole> partyRoles = new ArrayList<>();

    //     List of PartyRoleRelationships
//        1. DirectionalRelationship (Employer)
    private final List<PartyRoleRelationship> employmentRelationships = new ArrayList<>();

    public DepartmentDTO(PartyGroup department) {
        this.department = department;
    }

    public List<Person> getTeachers() {
        return teachers;
    }


    public PartyGroup getDepartment() {
        return department;
    }

    public List<PartyRoleRelationship> getEmploymentRelationships() {
        return employmentRelationships;
    }

    public List<PartyRole> getPartyRoles() {
        return partyRoles;
    }
}
