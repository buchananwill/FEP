package com.futuredyme.ServiceLayers.Dto.Academic;

import com.futuredyme.Data.Generic.Roles.Party.UserRole.UserRole;
import org.javatozod.GenerateZodSchema;

@GenerateZodSchema
public record StudentDTO(Long id, String name, int yearGroup) {

    public static StudentDTO extractFromUserRoleAndName(UserRole studentRole, String studentName, Integer studentYear) {
        Long userRoleId = studentRole.getId();
        return new StudentDTO(userRoleId, studentName, studentYear);
    }
}
