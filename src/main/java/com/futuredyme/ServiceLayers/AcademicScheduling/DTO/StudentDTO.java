package com.futuredyme.ServiceLayers.AcademicScheduling.DTO;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Sandbox.JuddCourseCacheFromDatabase;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.Outbound.StudentService;

public record StudentDTO(long id, String name, int yearGroup) {

    public static StudentDTO extractFromPerson(Person person, int yearGroup) {

        String subjectName = person.getPersonalName() + " " + person.getFamilyName();
        Long party_id = person.getParty_id();
        return new StudentDTO(party_id, subjectName, yearGroup);
    }

    public static StudentDTO extractFromUserPartyRole(UserPartyRole userPartyRole) {
        Person apply = StudentService.convertPartyToPersonOrNull().apply(userPartyRole.getPartyAssignedToRole());
        String personalAndFamilyNames = apply.getPersonalAndFamilyNames();
        Integer partyRoleId = userPartyRole.getPartyRoleId();
        int yearGroupInt = JuddCourseCacheFromDatabase.getYearGroupInt(userPartyRole.getPartyRoleType().getServiceProductCategory());
        return new StudentDTO((long) partyRoleId, personalAndFamilyNames, yearGroupInt);

    }

    public static StudentDTO extractFromUserPartyRoleAndPerson(UserPartyRole studentRole, Person person) {
        String personalAndFamilyNames = new String(person.getPersonalAndFamilyNames());
        int yearGroupInt = JuddCourseCacheFromDatabase.getYearGroupInt(studentRole.getPartyRoleType().getServiceProductCategory());
        long partyRoleId = studentRole.getPartyRoleId();
        return new StudentDTO(partyRoleId, personalAndFamilyNames, yearGroupInt);
    }
}
