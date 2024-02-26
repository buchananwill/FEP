package com.futuredyme.ServiceLayers.WorkshopScheduling.Dto;

import com.futuredyme.Data.Generic.Party.Party;
import com.futuredyme.Data.Generic.Roles.ProviderRole;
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
        List<ServiceCompetencyDto> serviceCompetencyDtoList
) {

    public static ProviderRoleDto extract(ProviderRole providerRole) {
        Long providerId = providerRole.getId();
        String providerRoleName = providerRole.getName();
        Party party = providerRole.getParty();
        String partyName = party.getName();
        Long partyId = party.getId();
        Long knowledgeDomainId = providerRole.getKnowledgeDomain().getId();
        String knowledgeDomainName = providerRole.getKnowledgeDomain().getName();
        List<ServiceCompetencyDto> list = providerRole.getServiceCompetencies().stream().map(ServiceCompetencyDto::new).sorted(Comparator.comparing(ServiceCompetencyDto::serviceProductTypeId)).toList();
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
