package com.futuredyme.ServiceLayers.V2.Services.Party.Roles;

import com.futuredyme.Dto.Generic.Types.ProviderRoleTypeDto;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.ServiceLayers.Repositories.ProviderRoleTypeRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractTypeService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.function.Function;

@Service
public class ProviderRoleTypeService extends AbstractTypeService<ProviderRole, ProviderRoleType, ProviderRoleTypeDto> {

    private final ProviderRoleTypeRepository providerRoleTypeRepository;

    public ProviderRoleTypeService(ProviderRoleTypeRepository providerRoleTypeRepository) {
        this.providerRoleTypeRepository = providerRoleTypeRepository;
    }

    @Override
    public ProviderRoleType getOrCreateType(ProviderRoleTypeDto dto) {
        return providerRoleTypeRepository.findByName(dto.getName()).orElseGet(() -> getEntityCreateAndSaveFunction().apply(dto));
    }

    @Override
    protected Function<ProviderRoleTypeDto, ProviderRoleType> getEntityCreateAndSaveFunction() {
        return (providerRoleTypeDto) -> providerRoleTypeRepository.save(getEntityCreationFunction().apply(providerRoleTypeDto));
    }

    @Override
    protected Function<ProviderRoleTypeDto, ProviderRoleType> getEntityCreationFunction() {
        return (providerRoleTypeDto -> new ProviderRoleType(providerRoleTypeDto.getName()));
    }

    @Override
    protected JpaRepository<ProviderRoleType, Long> getRepository() {
        return providerRoleTypeRepository;
    }

    @Override
    protected JpaSpecificationExecutor<ProviderRoleType> getSpecificationExecutor() {
        return providerRoleTypeRepository;
    }
}
