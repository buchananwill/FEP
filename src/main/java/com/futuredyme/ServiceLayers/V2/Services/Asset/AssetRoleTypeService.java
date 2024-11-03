package com.futuredyme.ServiceLayers.V2.Services.Asset;

import com.futuredyme.Entities.Roles.Asset.AssetRole;
import com.futuredyme.Entities.Roles.Asset.AssetRoleType;
import com.futuredyme.Dto.Generic.Types.AssetRoleTypeDto;
import com.futuredyme.ServiceLayers.Repositories.AssetRoleTypeRepository;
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
public class AssetRoleTypeService extends AbstractTypeService<AssetRole, AssetRoleType, AssetRoleTypeDto> {

    private final AssetRoleTypeRepository assetRoleTypeRepository;

    public AssetRoleTypeService(AssetRoleTypeRepository assetRoleTypeRepository) {
        this.assetRoleTypeRepository = assetRoleTypeRepository;
    }

    @Override
    protected Specification<AssetRoleType> createSpecFromDto(AssetRoleTypeDto assetRoleTypeDto) {
        String name = assetRoleTypeDto.getName();
        return SpecificationUtils.createSpecification(root -> root.get("name"), name);
    }

    @Override
    protected Function<AssetRoleTypeDto, AssetRoleType> getEntityCreationFunction() {
        return (assetRoleTypeDto -> new AssetRoleType(assetRoleTypeDto.getName()));
    }

    @Override
    protected JpaRepository<AssetRoleType, Long> getRepository() {
        return assetRoleTypeRepository;
    }

    @Override
    protected JpaSpecificationExecutor<AssetRoleType> getSpecificationExecutor() {
        return assetRoleTypeRepository;
    }

    public List<AssetRoleType> findByName(Set<String> roleTypeNameSet) {
        return assetRoleTypeRepository.findByNameIn(roleTypeNameSet);
    }
}
