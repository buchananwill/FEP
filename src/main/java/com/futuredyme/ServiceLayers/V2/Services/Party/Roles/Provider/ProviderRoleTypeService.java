package com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider;

import com.futuredyme.Dto.Generic.Types.ProviderRoleTypeDto;
import com.futuredyme.Entities.Roles.Asset.AssetRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.ServiceLayers.Repositories.ProviderRoleTypeRepository;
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
public class ProviderRoleTypeService extends AbstractTypeService<ProviderRole, ProviderRoleType, ProviderRoleTypeDto> {

    private final ProviderRoleTypeRepository providerRoleTypeRepository;

    public ProviderRoleTypeService(ProviderRoleTypeRepository providerRoleTypeRepository) {
        this.providerRoleTypeRepository = providerRoleTypeRepository;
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

    @Override
    protected Specification<ProviderRoleType> createSpecFromDto(ProviderRoleTypeDto providerRoleTypeDto) {
        String name = providerRoleTypeDto.getName();
        return SpecificationUtils.createSpecification(providerRoleTypeRoot -> providerRoleTypeRoot.get("name"), name);
    }

    public List<ProviderRoleType> findByName(Set<String> roleTypeNameSet) {
        return providerRoleTypeRepository.findByNameIn(roleTypeNameSet);
    }
}
