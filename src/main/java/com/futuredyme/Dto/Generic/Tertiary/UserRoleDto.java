package com.futuredyme.Dto.Generic.Tertiary;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.futuredyme.Dto.Generic.Types.UserRoleTypeDto;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Party.Person.Person;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRoleType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevelSeries;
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
        Long id, String name,
        LocalDateTime startDate,
        LocalDateTime thruDate,
        String knowledgeLevelSeriesName,
        Long knowledgeLevelSeriesId,
        String partyName,
        Long partyId,
        String partyType,
        LocalDate partyDateOfBirth, UserRoleTypeDto userRoleType) implements Serializable, DtoWrapper<UserRole, UserRoleDto, Long> {

    public UserRoleDto(UserRole userRole) {
        this(
                userRole.getId(), userRole.getName(),
                userRole.getStartDate(),
                userRole.getThruDate(),
                userRole.getKnowledgeLevelSeries().getName(),
                userRole.getKnowledgeLevelSeries().getId(),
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