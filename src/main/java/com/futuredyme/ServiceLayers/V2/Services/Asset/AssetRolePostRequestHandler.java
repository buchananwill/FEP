package com.futuredyme.ServiceLayers.V2.Services.Asset;

import com.futuredyme.Dto.AvailabilitySummaryDto;
import com.futuredyme.Dto.Generic.Secondary.AssetDto;
import com.futuredyme.Dto.Generic.Secondary.AssetRoleDto;
import com.futuredyme.Dto.Generic.Types.AssetRoleTypeDto;
import com.futuredyme.Dto.RolePostRequest;
import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Asset.AssetType;
import com.futuredyme.Entities.Roles.Asset.*;
import com.futuredyme.Entities.Roles.AvailabilityCode;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.ServiceLayers.Repositories.AssetRepository;
import com.futuredyme.ServiceLayers.Repositories.AssetRoleRepository;
import com.futuredyme.ServiceLayers.Repositories.AssetRoleWorkTaskSuitabilityRepository;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.RolePostRequestHandler;
import com.futuredyme.ServiceLayers.V2.Services.Time.CycleSubspanService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.WorkTaskTypeService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class AssetRolePostRequestHandler extends RolePostRequestHandler<AssetDto, Asset, AssetRole, AssetRoleTypeWorkTaskTypeSuitability, AssetRoleAvailability, AssetRoleDto, AssetRoleType> {
    private final AssetService assetService;
    private final WorkTaskTypeService workTaskTypeService;
    private final AssetRoleTypeService assetRoleTypeService;

    @Override
    protected Map<String, AssetRoleType> getStringToRoleTypeMap(RolePostRequest<AssetDto> request) {
        return getStringToRoleTypeMap(List.of(request));
    }

    @Override
    protected Map<String, AssetRoleType> getStringToRoleTypeMap(List<RolePostRequest<AssetDto>> rolePostRequests) {
        Set<String> roleTypeNameSet = rolePostRequests.stream().map(RolePostRequest::getRoleDataMap)
                .map(Map::keySet)
                .flatMap(Collection::stream)
                .collect(Collectors.toSet());
        return MappingFunctions.getNameToEntityMap(assetRoleTypeService.findByName(roleTypeNameSet));
    }

    @Override
    protected AssetRoleTypeWorkTaskTypeSuitability createSuitability(Asset asset, AssetRoleType assetRoleType, WorkTaskType workTaskType) {
        return new AssetRoleTypeWorkTaskTypeSuitability(asset, assetRoleType, workTaskType);
    }

    private final AssetRoleWorkTaskSuitabilityRepository assetRoleWorkTaskSuitabilityRepository;
    private final AssetRoleService assetRoleService;
    private final AssetRoleAvailabilityRepository assetRoleAvailabilityRepository;
    private final CycleSubspanService cycleSubspanService;
    private final AssetRepository assetRepository;
    private final AssetRoleRepository assetRoleRepository;

    public AssetRolePostRequestHandler(AssetService assetService, WorkTaskTypeService workTaskTypeService, AssetRoleTypeService assetRoleTypeService,
                                       AssetRoleWorkTaskSuitabilityRepository assetRoleWorkTaskSuitabilityRepository, AssetRoleService assetRoleService,
                                       AssetRoleAvailabilityRepository assetRoleAvailabilityRepository, CycleSubspanService cycleSubspanService,
                                       AssetRepository assetRepository, AssetRoleRepository assetRoleRepository) {
        super();
        this.assetService = assetService;
        this.workTaskTypeService = workTaskTypeService;
        this.assetRoleTypeService = assetRoleTypeService;
        this.assetRoleWorkTaskSuitabilityRepository = assetRoleWorkTaskSuitabilityRepository;
        this.assetRoleService = assetRoleService;
        this.assetRoleAvailabilityRepository = assetRoleAvailabilityRepository;
        this.cycleSubspanService = cycleSubspanService;
        this.assetRepository = assetRepository;
        this.assetRoleRepository = assetRoleRepository;
    }

    @Override
    protected AssetRoleDto toDto(AssetRole assetRole) {
        return assetRole.convertToDto();
    }

    @Override
    protected Function<AssetDto, Asset> baseEntityDtoPersister() {
        return assetService::getOrCreateEntity;
    }

    @Override
    protected Function<List<AssetDto>, List<Asset>> baseEntityDtoListPersister() {
        return list -> {
            Map<String, AssetType> assetTypeMap = list.stream()
                    .map(AssetDto::type)
                    .distinct()
                    .map(assetService.getTypeService()::getOrCreateEntity)
                    .collect(Collectors.toMap(
                            AssetType::getName,
                            Function.identity()
                    ));
            return assetRepository.saveAllAndFlush(list.stream().map(dto -> new Asset(dto.name(), assetTypeMap.get(dto.type().getName()))).toList());
        };
    }

    @Override
    protected WorkTaskTypeService workTaskTypeService() {
        return workTaskTypeService;
    }

    @Override
    protected AssetRoleTypeWorkTaskTypeSuitability suitabilityPipelineWithoutSave(Asset asset, String roleTypeName, WorkTaskType workTaskType) {
        AssetRoleType assetRoleType = assetRoleTypeService.getOrCreateEntity(new AssetRoleTypeDto(null, roleTypeName));
        return new AssetRoleTypeWorkTaskTypeSuitability(asset, assetRoleType, workTaskType);
    }

    @Override
    protected JpaRepository<AssetRoleTypeWorkTaskTypeSuitability, ?> getSuitabilityRepository() {
        return assetRoleWorkTaskSuitabilityRepository;
    }

    @Override
    protected BiFunction<Asset, String, AssetRole> roleEntityFromBaseAndTypeName() {
        return ((asset, assetRoleTypeName) -> {
            AssetRoleType assetRoleType = assetRoleTypeService.getOrCreateEntity(new AssetRoleTypeDto(null, assetRoleTypeName));
            return assetRoleService.getOrCreateEntity(new AssetRoleDto(
                    null,
                    assetRoleType.convertToDto(),
                    null,
                    asset.getId(),
                    null,
                    asset.getName()
            ));
        });
    }

    @Override
    protected Map<Asset, Map<String, AssetRole>> getBaseEntityToStringToRoleEntityMap(Map<AssetDto, Asset> assetDtoAssetMap, List<RolePostRequest<AssetDto>> rolePostRequests, Map<String, AssetRoleType> stringToRoleTypeMap) {
        HashMap<Asset, Map<String, AssetRole>> assetMapHashMap = new HashMap<>();


        for (RolePostRequest<AssetDto> rolePostRequest : rolePostRequests) {
            Asset asset = assetDtoAssetMap.get(rolePostRequest.getBaseEntity());
            Map<String, AssetRole> stringAssetRoleMap = assetMapHashMap.computeIfAbsent(asset, k -> new HashMap<>());
            List<AvailabilitySummaryDto> availabilitySummaryDtos = rolePostRequest.getRoleDataMap().values().stream()
                    .map(RolePostRequest.RoleData::availabilities)
                    .flatMap(Collection::stream)
                    .toList();
            for (AvailabilitySummaryDto availability : availabilitySummaryDtos) {
                stringAssetRoleMap.computeIfAbsent(availability.roleTypeName(), k -> new AssetRole(asset, k, stringToRoleTypeMap.get(k)));
            }
        }

        List<AssetRole> list = assetMapHashMap.values().stream().map(Map::values).flatMap(Collection::stream)
                .toList();
        assetRoleRepository.saveAllAndFlush(list);

        return assetMapHashMap;

    }

    @Override
    protected AssetRoleAvailability createWithoutSave(AssetRole assetRole, CycleSubspan cycleSubspan, AvailabilityCode availabilityCode) {
        return new AssetRoleAvailability(assetRole, cycleSubspan, availabilityCode);
    }

    @Override
    protected JpaRepository<AssetRoleAvailability, ?> getAvailabilityRepository() {
        return assetRoleAvailabilityRepository;
    }

    @Override
    protected CycleSubspanService cycleSubspanService() {
        return cycleSubspanService;
    }
}
