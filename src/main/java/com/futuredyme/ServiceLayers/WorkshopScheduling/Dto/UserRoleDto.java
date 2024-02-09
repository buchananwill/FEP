package com.futuredyme.ServiceLayers.WorkshopScheduling.Dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.futuredyme.Data.Generic.Roles.UserRole;
import org.javatozod.GenerateZodSchema;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * DTO for {@link com.futuredyme.Data.Generic.Roles.UserRole}
 */

@JsonIgnoreProperties(ignoreUnknown = true)
public record UserRoleDto(
                          String name,
                          Integer id,
                          LocalDateTime startDate,
                          LocalDateTime thruDate,
                          String serviceCategoryName,
                          Integer serviceCategoryId,
                          String partyName,
                          Integer partyId,
                          String partyType,
                          LocalDate partyDateOfBirth) implements Serializable {
    public UserRoleDto(String name, Integer id, LocalDateTime startDate, LocalDateTime thruDate, String serviceCategoryName, Integer serviceCategoryId, String partyName, Integer partyId, String partyType, LocalDate partyDateOfBirth) {
        this.name = name;
        this.id = id;
        this.startDate = startDate;
        this.thruDate = thruDate;
        this.serviceCategoryName = serviceCategoryName;
        this.serviceCategoryId = serviceCategoryId;
        this.partyName = partyName;
        this.partyId = partyId;
        this.partyType = partyType;
        this.partyDateOfBirth = partyDateOfBirth;
    }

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