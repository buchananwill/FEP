package com.futuredyme.ServiceLayers.AcademicScheduling.Dto;

import com.futuredyme.Data.Generic.Party.Person;
import com.futuredyme.Data.Generic.Roles.ServiceRequirement;
import com.futuredyme.Data.Generic.Roles.UserRole;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.ServiceLayers.AcademicScheduling.Outbound.Services.StudentService;
import org.javatozod.GenerateZodSchema;

@GenerateZodSchema
public record StudentDTO(Integer id, String name, int yearGroup) {

    public static StudentDTO extractFromPerson(Person person, int yearGroup) {

        String subjectName = person.getPersonalName() + " " + person.getFamilyName();
        Integer party_id = person.getId();
        return new StudentDTO(party_id, subjectName, yearGroup);
    }

    public static StudentDTO extractFromUserPartyRole(UserRole userRole) {
        Person apply = StudentService.convertPartyToPersonOrNull().apply(userRole.getParty());
        String personalAndFamilyNames = apply.getPersonalAndFamilyNames();
        Integer partyRoleId = userRole.getId();
        int yearGroupInt = userRole.getServiceRequirements().stream().map(ServiceRequirement::getKnowledgeLevel).mapToInt(KnowledgeLevel::getLevelOrdinal).max().orElse(0);
        return new StudentDTO(partyRoleId, personalAndFamilyNames, yearGroupInt);

    }

    public static StudentDTO extractFromUserRoleAndName(UserRole studentRole, String studentName, Integer studentYear) {
        int userRoleId = studentRole.getId();
        return new StudentDTO(userRoleId, studentName, studentYear);
    }
}
