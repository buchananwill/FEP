package com.futuredyme.Sandbox.GeneratorsV2.BulkRequestProcessors;

import com.futuredyme.Dto.Bespoke.InitRequests.AssetRolePostRequest;
import com.futuredyme.Dto.Bespoke.InitRequests.BulkRepeatPostRequest;
import com.futuredyme.Dto.Generic.Secondary.AssetRoleDto;
import com.futuredyme.Dto.Generic.Types.AssetTypeDto;
import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Roles.Asset.AssetRole;
import com.futuredyme.Entities.Roles.Asset.AssetRoleType;
import com.futuredyme.Entities.Roles.Asset.AssetRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.ServiceLayers.Repositories.AssetRoleWorkTaskSuitabilityRepository;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Sandbox.CoreTypes.AssetTypes;
import com.futuredyme.Sandbox.GeneratorsV2.AssetGenerator;
import com.futuredyme.ServiceLayers.V2.Services.Asset.AssetRoleService;
import com.futuredyme.ServiceLayers.V2.Services.Asset.AssetRoleTypeService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.WorkTaskTypeService;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

@Component
public class AssetRoleBulkRequestProcessor extends AbstractBulkRequestProcessor<AssetRolePostRequest, AssetRole, Asset> {

    private final WorkTaskTypeService workTaskTypeService;
    private final AssetRoleTypeService assetRoleTypeService;
    private final AssetRoleService assetRoleService;
    private final AssetRoleWorkTaskSuitabilityRepository assetRoleWorkTaskSuitabilityRepository;
    private final BulkPostRequestSliceAndMergeProcessor<AssetRolePostRequest, AssetRole> bulkPostRequestSliceAndMergeProcessor = new BulkPostRequestSliceAndMergeProcessor<>(this::handleRequest);
    private final AssetGenerator assetGenerator;

    public void setAssetTypeDto(AssetTypeDto assetTypeDto) {
        this.assetTypeDto = assetTypeDto;
    }

    private AssetTypeDto assetTypeDto = new AssetTypeDto(null, AssetTypes.CLASS_ROOM_ASSET_TYPE_NAME, false);



    public AssetRoleBulkRequestProcessor(WorkTaskTypeService workTaskTypeService, AssetRoleTypeService assetRoleTypeService, AssetRoleService assetRoleService, AssetRoleWorkTaskSuitabilityRepository assetRoleSuitabilityService1, AssetGenerator assetGenerator) {
        this.workTaskTypeService = workTaskTypeService;
        this.assetRoleTypeService = assetRoleTypeService;
        this.assetRoleService = assetRoleService;
        this.assetRoleWorkTaskSuitabilityRepository = assetRoleSuitabilityService1;
        this.assetGenerator = assetGenerator;
    }

    @Override
    protected Supplier<Asset> getBaseEntitySupplier() {
        return assetGenerator.apply(assetTypeDto);
    }


    public List<AssetRole> handleBulkRequestWithAssetTypeDto(BulkRepeatPostRequest<AssetRolePostRequest> bulkPostRequest, AssetTypeDto assetTypeDto) {
        setAssetTypeDto(assetTypeDto);
        return super.handleBulkRequest(bulkPostRequest);
    }



    @Override
    protected Function<AssetRolePostRequest, AssetRole> getSecondaryEntityFactory(Asset asset) {
        return (assetRolePostRequest -> {
            AssetRoleType assetRoleType = assetRoleTypeService.getOrCreateEntity(assetRolePostRequest.roleTypeExample());
            AssetRoleDto providerRoleDto = new AssetRoleDto(
                    null,
                    assetRoleType.convertToDto(),
                    assetRoleType.getName() + asset.getId(),
                    asset.getId(),
                    null,
                    asset.getName()
            );
            AssetRole providerRole = assetRoleService.getOrCreateEntity(providerRoleDto);
            List<WorkTaskType> entitiesFromDtoExampleList = workTaskTypeService.getEntitiesFromDtoExampleList(assetRolePostRequest.workTaskTypeExampleList());
            Function<WorkTaskType, AssetRoleTypeWorkTaskTypeSuitability> suitabilityMapper = (wtt) -> {
                AssetRoleTypeWorkTaskTypeSuitability assetRoleTypeWorkTaskTypeSuitability = new AssetRoleTypeWorkTaskTypeSuitability(asset, assetRoleType, wtt);
                assetRoleTypeWorkTaskTypeSuitability.setRating(assetRolePostRequest.rating());
                return assetRoleTypeWorkTaskTypeSuitability;
            };
            List<AssetRoleTypeWorkTaskTypeSuitability> list = entitiesFromDtoExampleList.stream()
                    .map(suitabilityMapper)
                    .toList();
            assetRoleWorkTaskSuitabilityRepository.saveAllAndFlush(list);
            return providerRole;
        });


    }

    @Override
    protected BulkPostRequestSliceAndMergeProcessor<AssetRolePostRequest, AssetRole> getBulkPostRequestProcessor() {
        return bulkPostRequestSliceAndMergeProcessor;
    }

    @Override
    @NotNull
    protected Consumer<List<AssetRole>> getPostCreationConsumer() {
        return list -> {/*
        no post processing currently required.
        */};
    }
}
