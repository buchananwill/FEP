package com.futuredyme.Dto.Bespoke;

import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import org.javatozod.GenerateZodSchema;

@GenerateZodSchema
public record StudentDTO(Long id, String name, int yearGroup) {

    public static StudentDTO extractFromUserRoleAndName(UserRole studentRole, String studentName, Integer studentYear) {
        Long userRoleId = studentRole.getId();
        return new StudentDTO(userRoleId, studentName, studentYear);
    }
}
