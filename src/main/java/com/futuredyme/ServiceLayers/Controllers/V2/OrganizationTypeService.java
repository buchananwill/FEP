package com.futuredyme.ServiceLayers.Controllers.V2;

import com.futuredyme.Dto.Generic.Graph.GraphDto;
import com.futuredyme.Dto.Generic.Graph.GraphDtoPutRequestBody;
import com.futuredyme.Dto.Generic.Types.OrganizationTypeDto;
import com.futuredyme.Dto.Interfaces.DtoWrapper;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Party.Organization.OrganizationType;
import com.futuredyme.Entities.Party.Organization.OrganizationTypeClosure;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrganizationTypeService implements TypeService<Organization, OrganizationType, OrganizationTypeDto>, GraphService<OrganizationType, OrganizationTypeDto, OrganizationTypeClosure> {
    @Override
    public OrganizationTypeDto getDtoById(Long id) {
        return null;
    }

    @Override
    public OrganizationTypeDto createEntity(DtoWrapper<OrganizationType, OrganizationTypeDto, Long> entityDto) {
        return null;
    }

    @Override
    public OrganizationTypeDto updateEntity(Long id, OrganizationTypeDto organizationTypeDto) {
        return null;
    }

    @Override
    public void deleteEntity(Long id) {

    }

    @Override
    public List<OrganizationTypeDto> getDtoList() {
        return null;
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
