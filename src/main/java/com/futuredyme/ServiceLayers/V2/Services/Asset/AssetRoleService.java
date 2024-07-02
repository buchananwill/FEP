package com.futuredyme.ServiceLayers.V2.Services.Asset;

import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Roles.Asset.AssetRole;
import com.futuredyme.Dto.Generic.Secondary.AssetRoleDto;
import com.futuredyme.Entities.Roles.Asset.AssetRoleType;
import com.futuredyme.Dto.Generic.Types.AssetRoleTypeDto;
import com.futuredyme.Sandbox.GeneratorsV2.AssetRoleGenerator;
import com.futuredyme.ServiceLayers.V2.Interfaces.TypeService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseWithTypeService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class AssetRoleService extends AbstractBaseWithTypeService<AssetRole, AssetRoleDto, Long, AssetRoleType, AssetRoleTypeDto> {

    private final AssetRoleRepository assetRoleRepository;

    private final AssetRoleTypeService assetRoleTypeService;

    private final AssetService assetService;

    private final AssetRoleGenerator assetRoleGenerator;

    public AssetRoleService(AssetRoleRepository assetRoleRepository, AssetRoleTypeService assetRoleTypeService, AssetService assetService, AssetRoleGenerator assetRoleGenerator) {
        this.assetRoleRepository = assetRoleRepository;
        this.assetRoleTypeService = assetRoleTypeService;
        this.assetService = assetService;
        this.assetRoleGenerator = assetRoleGenerator;
    }

    @Override
    protected JpaRepository<AssetRole, Long> getRepository() {
        return assetRoleRepository;
    }

    @Override
    protected JpaSpecificationExecutor<AssetRole> getSpecificationExecutor() {
        return assetRoleRepository;
    }

    @Override
    protected TypeService<AssetRole, AssetRoleType, AssetRoleTypeDto> getTypeService() {
        return assetRoleTypeService;
    }

    @Override
    protected BiFunction<AssetRoleType, AssetRoleDto, AssetRole> getCreateEntityWithTypeAndDtoFunction() {
        return ((assetRoleType, assetRoleDto) -> {
            Asset asset = assetService.getEntityById(assetRoleDto.getAssetId());
            return new AssetRole(asset, assetRoleDto.getName(), assetRoleType);
        });
    }

    @Override
    protected Function<AssetRoleDto, AssetRoleTypeDto> getTypeDtoFromDtoExtractor() {
        return AssetRoleDto::getType;
    }

    @Override
    protected PatchFromDto<AssetRole, AssetRoleDto> getPatchWithoutType() {
        return (assetRole, assetRoleDto) -> {
            assetRole.setName(assetRoleDto.getName());
            return assetRole;
        };

    }


    private List<AssetRole> generateAssetRoles(Integer howMany, Long knowledgeDomainId, String providerRoleTypeName, Boolean isMoveable, String assetTypeName) {
        List<AssetRole> assetRoles = assetRoleGenerator.generateRoles(howMany, knowledgeDomainId, providerRoleTypeName, isMoveable, assetTypeName);
//        assetRoleRepository.flush();
        return assetRoles;
    }

    @Transactional
    public Map<Long, List<AssetRoleDto>> generateAssetRolesFromKnowledgeDomainMap(Map<Long, Integer> knowledgeDomainMap, String assetRoleTypeName, Boolean isMoveable, String assetTypeName) {
        return knowledgeDomainMap.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> generateAssetRoles(entry.getValue(), entry.getKey(), assetRoleTypeName, isMoveable, assetTypeName).stream().map(AssetRole::convertToDto).toList()
        ));
    }
}
