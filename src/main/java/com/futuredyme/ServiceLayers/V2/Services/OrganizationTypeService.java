package com.futuredyme.ServiceLayers.V2.Services;

import com.futuredyme.Dto.Generic.Types.OrganizationTypeDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Party.Organization.OrganizationType;
import com.futuredyme.ServiceLayers.Repositories.OrganizationTypeRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import java.util.function.Function;

@Service
public class OrganizationTypeService extends AbstractTypeService<Organization, OrganizationType, OrganizationTypeDto> {

    private final OrganizationTypeRepository organizationTypeRepository;

    public OrganizationTypeService(OrganizationTypeRepository organizationTypeRepository) {
        this.organizationTypeRepository = organizationTypeRepository;
    }


    @Override
    JpaRepository<OrganizationType, Long> getRepository() {
        return organizationTypeRepository;
    }

    /**
     * Ignores id field. Logic could be extracted to take advantage or interfaces?
     * */
    @Override
    Function<OrganizationTypeDto, OrganizationType> getEntityCreationFunction() {
        return dto -> new OrganizationType(dto.getName());
    }

    @Override
    PatchFromDto<OrganizationType, OrganizationTypeDto> getPatchingFunction() {
        return (organizationType, organizationTypeDto) -> {
            organizationType.setName(organizationTypeDto.getName());
            return organizationType;
        };
    }


}
