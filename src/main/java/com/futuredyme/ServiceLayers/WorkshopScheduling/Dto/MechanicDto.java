package com.futuredyme.ServiceLayers.WorkshopScheduling.Dto;

import com.futuredyme.GenericData.PhysicalEntities.Party.Party;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ProviderRole;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ServiceCompetency;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.ServiceCompetencyDto;

import java.util.Comparator;
import java.util.List;

/**
 * A type of Provider Role
 * */
public record MechanicDto(
        String name,
        Integer id,
        String partyName,
        Integer partyId,
        Integer knowledgeDomainId,
        String knowledgeDomainName,
        List<ServiceCompetencyDto> serviceCompetencyDtoList
) {

    public static MechanicDto extract(ProviderRole providerRole) {
        Integer providerId = providerRole.getId();
        String providerRoleName = providerRole.getName();
        Party party = providerRole.getParty();
        String partyName = party.getName();
        Integer partyId = party.getId();
        Integer knowledgeDomainId = providerRole.getKnowledgeDomain().getId();
        String knowledgeDomainName = providerRole.getKnowledgeDomain().getName();
        List<ServiceCompetencyDto> list = providerRole.getServiceCompetencies().stream().map(ServiceCompetencyDto::new).sorted(Comparator.comparing(ServiceCompetencyDto::serviceProductTypeId)).toList();
        return new MechanicDto(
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
