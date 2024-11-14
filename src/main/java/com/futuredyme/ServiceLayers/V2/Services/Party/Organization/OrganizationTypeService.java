package com.futuredyme.ServiceLayers.V2.Services.Party.Organization;

import com.futuredyme.Dto.Generic.Types.OrganizationTypeDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Party.Organization.OrganizationType;
import com.futuredyme.ServiceLayers.Repositories.OrganizationTypeRepository;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.V2.Services.AbstractTypeService;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.function.Function;

@Service
public class OrganizationTypeService extends AbstractTypeService<Organization, OrganizationType, OrganizationTypeDto> {
    @Override
    protected JpaSpecificationExecutor<OrganizationType> getSpecificationExecutor() {
        return organizationTypeRepository;
    }

    private final OrganizationTypeRepository organizationTypeRepository;

    public OrganizationTypeService(OrganizationTypeRepository organizationTypeRepository) {
        this.organizationTypeRepository = organizationTypeRepository;
    }

    @Override
    protected Specification<OrganizationType> createSpecFromDto(OrganizationTypeDto organizationTypeDto) {
        return SpecificationUtils.createSpecification(root -> root.get("name"), organizationTypeDto.getName());
    }

    @Override
    public JpaRepository<OrganizationType, Long> getRepository() {
        return organizationTypeRepository;
    }

    @Override
    protected Function<OrganizationTypeDto, OrganizationType> getEntityCreationFunction() {
        return (dto) ->
                new OrganizationType(dto.getName());
    }



    @Override
    protected PatchFromDto<OrganizationType, OrganizationTypeDto> getPatchingFunction() {
        return (organizationType, organizationTypeDto) -> {
            organizationType.setName(organizationTypeDto.getName());
            return organizationType;
        };
    }


    public List<OrganizationType> findByNameIn(Set<String> typeNameSet) {
        return organizationTypeRepository.findByNameIn(typeNameSet);
    }
}
