package com.futuredyme.ServiceLayers.Dto.Academic;

import com.futuredyme.Data.Generic.Party.Person;
import com.futuredyme.Data.Generic.Roles.Party.ServiceRequirement;
import com.futuredyme.Data.Generic.Roles.Party.UserRole;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.ServiceLayers.Services.Academic.StudentService;
import org.javatozod.GenerateZodSchema;

@GenerateZodSchema
public record StudentDTO(Long id, String name, int yearGroup) {

    public static StudentDTO extractFromUserPartyRole(UserRole userRole) {
        Person apply = StudentService.convertPartyToPersonOrNull().apply(userRole.getParty());
        String personalAndFamilyNames = apply.getPersonalAndFamilyNames();
        Long partyRoleId = userRole.getId();
        int yearGroupInt = userRole.getServiceRequirements().stream().map(ServiceRequirement::getKnowledgeLevel).mapToInt(KnowledgeLevel::getLevelOrdinal).max().orElse(0);
        return new StudentDTO(partyRoleId, personalAndFamilyNames, yearGroupInt);

    }

    public static StudentDTO extractFromUserRoleAndName(UserRole studentRole, String studentName, Integer studentYear) {
        Long userRoleId = studentRole.getId();
        return new StudentDTO(userRoleId, studentName, studentYear);
    }
}
