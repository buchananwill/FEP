package com.futuredyme.ServiceLayers.Controllers.V2;

import com.futuredyme.Dto.Generic.Graph.GraphDto;
import com.futuredyme.Dto.Generic.Graph.GraphDtoPutRequestBody;
import com.futuredyme.Dto.Generic.Types.OrganizationTypeDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Party.Organization.OrganizationType;
import com.futuredyme.Entities.Party.Organization.OrganizationTypeClosure;
import com.futuredyme.ServiceLayers.Repositories.OrganizationTypeRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import java.util.function.Function;

@Service
public class OrganizationTypeService extends AbstractBaseService<OrganizationType, OrganizationTypeDto, Long> implements TypeService<Organization, OrganizationType, OrganizationTypeDto>, GraphService<OrganizationType, OrganizationTypeDto, OrganizationTypeClosure> {

    private final OrganizationTypeRepository organizationTypeRepository;

    public OrganizationTypeService(OrganizationTypeRepository organizationTypeRepository) {
        this.organizationTypeRepository = organizationTypeRepository;
    }

    @Override
    JpaRepository<OrganizationType, Long> getRepository() {
        return organizationTypeRepository;
    }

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


    @Override
    public GraphDto<OrganizationTypeDto> getGraph() {
        return null;
    }

    @Override
    public GraphDto<OrganizationTypeDto> putGraphDto(GraphDtoPutRequestBody<OrganizationTypeDto> graphDtoPutRequestBody) {
        return null;
    }
}
