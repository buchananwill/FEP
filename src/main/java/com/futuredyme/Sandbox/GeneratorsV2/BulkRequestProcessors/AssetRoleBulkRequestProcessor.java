package com.futuredyme.Sandbox.GeneratorsV2.BulkRequestProcessors;

import com.futuredyme.Dto.InitRequests.AssetRolePostRequest;
import com.futuredyme.Dto.InitRequests.BulkRepeatPostRequest;
import com.futuredyme.Dto.Generic.Secondary.AssetRoleDto;
import com.futuredyme.Dto.Generic.Types.AssetTypeDto;
import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Roles.Asset.*;
import com.futuredyme.Entities.Roles.AvailabilityCode;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.ServiceLayers.Repositories.AssetRoleWorkTaskSuitabilityRepository;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Sandbox.CoreTypes.AssetTypes;
import com.futuredyme.Sandbox.GeneratorsV2.AssetGenerator;
import com.futuredyme.ServiceLayers.Repositories.CycleSubspanRepository;
import com.futuredyme.ServiceLayers.V2.Services.Asset.AssetRoleService;
import com.futuredyme.ServiceLayers.V2.Services.Asset.AssetRoleTypeService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.WorkTaskTypeService;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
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
    private final CycleSubspanRepository cycleSubspanRepository;

    @Setter
    private AssetTypeDto assetTypeDto = new AssetTypeDto(null, AssetTypes.CLASS_ROOM_ASSET_TYPE_NAME, false);
    private final AssetRoleAvailabilityRepository assetRoleAvailabilityRepository;


    public AssetRoleBulkRequestProcessor(WorkTaskTypeService workTaskTypeService, AssetRoleTypeService assetRoleTypeService, AssetRoleService assetRoleService, AssetRoleWorkTaskSuitabilityRepository assetRoleSuitabilityService1, AssetGenerator assetGenerator, CycleSubspanRepository cycleSubspanRepository,
                                         AssetRoleAvailabilityRepository assetRoleAvailabilityRepository) {
        this.workTaskTypeService = workTaskTypeService;
        this.assetRoleTypeService = assetRoleTypeService;
        this.assetRoleService = assetRoleService;
        this.assetRoleWorkTaskSuitabilityRepository = assetRoleSuitabilityService1;
        this.assetGenerator = assetGenerator;
        this.cycleSubspanRepository = cycleSubspanRepository;
        this.assetRoleAvailabilityRepository = assetRoleAvailabilityRepository;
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
        List<CycleSubspan> allCycleSubspans = cycleSubspanRepository.findAll();
        return (providerRolesSaved) -> {
            List<AssetRoleAvailability> availabilityList = new ArrayList<>();
            for (CycleSubspan cycleSubspan : allCycleSubspans) {
                for (AssetRole providerRole : providerRolesSaved) {
                    availabilityList.add(new AssetRoleAvailability(providerRole, cycleSubspan, AvailabilityCode.TRUE));
                }
            }
            assetRoleAvailabilityRepository.saveAllAndFlush(availabilityList);
        };
    }
}
