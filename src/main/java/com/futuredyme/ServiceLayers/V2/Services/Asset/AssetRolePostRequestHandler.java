package com.futuredyme.ServiceLayers.V2.Services.Asset;

import com.futuredyme.Dto.Generic.Secondary.AssetDto;
import com.futuredyme.Dto.Generic.Secondary.AssetRoleDto;
import com.futuredyme.Dto.Generic.Types.AssetRoleTypeDto;
import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Roles.Asset.*;
import com.futuredyme.Entities.Roles.AvailabilityCode;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.ServiceLayers.Repositories.AssetRoleWorkTaskSuitabilityRepository;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.RolePostRequestHandler;
import com.futuredyme.ServiceLayers.V2.Services.Time.CycleSubspanService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.WorkTaskTypeService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import java.util.function.BiFunction;
import java.util.function.Function;

@Service
public class AssetRolePostRequestHandler extends RolePostRequestHandler<AssetDto, Asset, AssetRole, AssetRoleTypeWorkTaskTypeSuitability, AssetRoleAvailability, AssetRoleDto> {
    private final AssetService assetService;
    private final WorkTaskTypeService workTaskTypeService;
    private final AssetRoleTypeService assetRoleTypeService;
    private final AssetRoleWorkTaskSuitabilityRepository assetRoleWorkTaskSuitabilityRepository;
    private final AssetRoleService assetRoleService;
    private final AssetRoleAvailabilityRepository assetRoleAvailabilityRepository;
    private final CycleSubspanService cycleSubspanService;

    public AssetRolePostRequestHandler(AssetService assetService, WorkTaskTypeService workTaskTypeService, AssetRoleTypeService assetRoleTypeService,
                                       AssetRoleWorkTaskSuitabilityRepository assetRoleWorkTaskSuitabilityRepository, AssetRoleService assetRoleService,
                                       AssetRoleAvailabilityRepository assetRoleAvailabilityRepository, CycleSubspanService cycleSubspanService) {
        super();
        this.assetService = assetService;
        this.workTaskTypeService = workTaskTypeService;
        this.assetRoleTypeService = assetRoleTypeService;
        this.assetRoleWorkTaskSuitabilityRepository = assetRoleWorkTaskSuitabilityRepository;
        this.assetRoleService = assetRoleService;
        this.assetRoleAvailabilityRepository = assetRoleAvailabilityRepository;
        this.cycleSubspanService = cycleSubspanService;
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
