package com.futuredyme.ServiceLayers.V2.Services.Organization;

import com.futuredyme.Dto.Generic.Types.OrganizationTypeDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Party.Organization.OrganizationType;
import com.futuredyme.ServiceLayers.Repositories.OrganizationTypeRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractTypeService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.Optional;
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

    /**
     * Ignores id field. Logic could be extracted to take advantage or interfaces?
     * */
    @Override
    protected Function<OrganizationTypeDto, OrganizationType> getEntityCreateAndSaveFunction() {
        return this::getOrCreateType;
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
    public OrganizationType getOrCreateType(OrganizationTypeDto dto) {
        // Try to find by ID first
        Optional<OrganizationType> existingTypeById = getRepository().findById(dto.getId());
        if (existingTypeById.isPresent()) {
            return existingTypeById.get();
        }

        // If not found, try to find by name
        Optional<OrganizationType> existingTypeByName = organizationTypeRepository.findByName(dto.getName());
        if (existingTypeByName.isPresent()) {
            return existingTypeByName.get();
        }

        // If neither, create a new entity
        OrganizationType newType = getEntityCreationFunction().apply(dto);
        return organizationTypeRepository.save(newType);
    }

    @Override
    protected PatchFromDto<OrganizationType, OrganizationTypeDto> getPuttingFunction() {
        return (organizationType, organizationTypeDto) -> {
            organizationType.setName(organizationTypeDto.getName());
            return organizationType;
        };
    }


}
