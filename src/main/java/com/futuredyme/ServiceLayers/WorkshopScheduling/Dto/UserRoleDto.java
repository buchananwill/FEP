package com.futuredyme.ServiceLayers.WorkshopScheduling.Dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.futuredyme.Data.Generic.Roles.UserRole;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO for {@link com.futuredyme.Data.Generic.Roles.UserRole}
 */

@JsonIgnoreProperties(ignoreUnknown = true)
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
        LocalDate partyDateOfBirth) implements Serializable {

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
                userRole.getParty().getDateOfBirth()
        );
    }
}