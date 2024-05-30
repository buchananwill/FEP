package com.futuredyme.Dto.Generic.Tertiary;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.futuredyme.Dto.Generic.Types.UserRoleTypeDto;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO for {@link UserRole}
 */

@JsonIgnoreProperties(ignoreUnknown = true)
@GenerateZodSchema
public record UserRoleDto(
        String name,
        Long id,
        LocalDateTime startDate,
        LocalDateTime thruDate,
        String serviceCategoryName,
        Long serviceCategoryId,
        String partyName,
        Long partyId,
        String partyType,
        LocalDate partyDateOfBirth, UserRoleTypeDto userRoleType) implements Serializable, DtoWrapper<UserRole, UserRoleDto, Long> {

    public UserRoleDto(UserRole userRole) {
        this(
                userRole.getName(),
                userRole.getId(),
                userRole.getStartDate(),
                userRole.getThruDate(),
                userRole.getServiceCategory().getName(),
                userRole.getServiceCategory().getId(),
                userRole.getParty().getName(),
                userRole.getParty().getId(),
                userRole.getParty().getPartyType(),
                userRole.getParty().getDateOfBirth(),
                userRole.getUserRoleType().convertToDto()
        );
    }

    public static UserRoleDto extract(UserRole userRole) {
        return new UserRoleDto(userRole);
    }

    @Override
    public UserRoleDto unWrapDto() {
        return this;
    }

    @Override
    public Long getId() {
        return id();
    }
}