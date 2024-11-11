package com.futuredyme.Dto.Generic.Tertiary;

import com.futuredyme.Dto.Generic.Types.ProviderRoleTypeDto;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import org.javatozod.GenerateZodSchema;

import javax.annotation.Nullable;

/**
 * A type of Provider Role
 * Dto for {@link ProviderRole}
 * */
@GenerateZodSchema
public record ProviderRoleDto(
        String name,
        Long id,
        String partyName,
        Long partyId,
        @Nullable
        Long knowledgeDomainId,
        @Nullable
        String knowledgeDomainName,
        ProviderRoleTypeDto type) implements DtoWrapper<ProviderRole, ProviderRoleDto, Long>, LongIdentifiable {

    public static ProviderRoleDto extract(ProviderRole providerRole) {
        Long providerId = providerRole.getId();
        String providerRoleName = providerRole.getName();
        Party party = providerRole.getParty();
        String partyName = party.getName();
        Long partyId = party.getId();
        Long knowledgeDomainId = providerRole.getKnowledgeDomain() != null ? providerRole.getKnowledgeDomain().getId() : null;
        String knowledgeDomainName = providerRole.getKnowledgeDomain() != null ? providerRole.getKnowledgeDomain().getName() : null;
        ProviderRoleTypeDto providerRoleTypeDto = providerRole.getType().convertToDto();

        return new ProviderRoleDto(
                providerRoleName,
                providerId,
                partyName,
                partyId,
                knowledgeDomainId,
                knowledgeDomainName,
                providerRoleTypeDto
        );
    }


    @Override
    public ProviderRoleDto unWrapDto() {
        return this;
    }

    @Override
    public Long getId() {
        return id();
    }
}
