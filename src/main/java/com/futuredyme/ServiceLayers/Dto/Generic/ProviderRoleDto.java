package com.futuredyme.ServiceLayers.Dto.Generic;

import com.futuredyme.Data.Generic.Party.Party;
import com.futuredyme.Data.Generic.Roles.Party.ProviderRole;
import org.javatozod.GenerateZodSchema;

import java.util.Comparator;
import java.util.List;

/**
 * A type of Provider Role
 * */
@GenerateZodSchema
public record ProviderRoleDto(
        String name,
        Long id,
        String partyName,
        Long partyId,
        Long knowledgeDomainId,
        String knowledgeDomainName,
        List<WorkTaskCompetencyDto> workTaskCompetencyDtoList
) {

    public static ProviderRoleDto extract(ProviderRole providerRole) {
        Long providerId = providerRole.getId();
        String providerRoleName = providerRole.getName();
        Party party = providerRole.getParty();
        String partyName = party.getName();
        Long partyId = party.getId();
        Long knowledgeDomainId = providerRole.getKnowledgeDomain().getId();
        String knowledgeDomainName = providerRole.getKnowledgeDomain().getName();
        List<WorkTaskCompetencyDto> list = providerRole.getWorkTaskCompetencies().stream().map(WorkTaskCompetencyDto::new).sorted(Comparator.comparing(WorkTaskCompetencyDto::workTaskTypeId)).toList();
        return new ProviderRoleDto(
                providerRoleName,
                providerId,
                partyName,
                partyId,
                knowledgeDomainId,
                knowledgeDomainName,
                list
        );
    }


}
