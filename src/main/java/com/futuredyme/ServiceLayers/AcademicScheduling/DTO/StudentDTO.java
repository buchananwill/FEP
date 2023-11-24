package com.futuredyme.ServiceLayers.AcademicScheduling.DTO;

import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ServiceRequirement;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.ServiceLayers.AcademicScheduling.Services.Outbound.StudentService;

public record StudentDTO(Integer id, String name, int yearGroup) {

    public static StudentDTO extractFromPerson(Person person, int yearGroup) {

        String subjectName = person.getPersonalName() + " " + person.getFamilyName();
        Integer party_id = person.getId();
        return new StudentDTO(party_id, subjectName, yearGroup);
    }

    public static StudentDTO extractFromUserPartyRole(UserPartyRole userPartyRole) {
        Person apply = StudentService.convertPartyToPersonOrNull().apply(userPartyRole.getPartyAssignedToRole());
        String personalAndFamilyNames = apply.getPersonalAndFamilyNames();
        Integer partyRoleId = userPartyRole.getId();
        int yearGroupInt = userPartyRole.getServiceRequirements().stream().map(ServiceRequirement::getKnowledgeLevel).mapToInt(KnowledgeLevel::getLevelOrdinal).max().orElse(0);
        return new StudentDTO(partyRoleId, personalAndFamilyNames, yearGroupInt);

    }

    public static StudentDTO extractFromUserRoleAndName(UserPartyRole studentRole, String studentName) {

        int yearGroupInt = studentRole.getServiceRequirements().stream().map(ServiceRequirement::getKnowledgeLevel).mapToInt(KnowledgeLevel::getLevelOrdinal).max().orElse(0);
        int partyRoleId = studentRole.getId();
        return new StudentDTO(partyRoleId, studentName, yearGroupInt);
    }
}
