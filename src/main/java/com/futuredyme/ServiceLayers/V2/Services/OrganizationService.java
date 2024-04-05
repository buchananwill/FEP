package com.futuredyme.ServiceLayers.V2.Services;

import com.futuredyme.Dto.Generic.Primary.OrganizationDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.ServiceLayers.Repositories.OrganizationRepository;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import java.util.function.Function;

@Service
public class OrganizationService extends AbstractBaseService<Organization, OrganizationDto, Long> {

    private final OrganizationRepository organizationRepository;

    public OrganizationService(OrganizationRepository organizationRepository) {
        this.organizationRepository = organizationRepository;
    }

    @Override
    JpaRepository<Organization, Long> getRepository() {
        return organizationRepository;
    }

    @Override
    Function<OrganizationDto, Organization> getEntityCreationFunction() {
        return null;
    }

    @Override
    PatchFromDto<Organization, OrganizationDto> getPatchingFunction() {
        return null;
    }


}
