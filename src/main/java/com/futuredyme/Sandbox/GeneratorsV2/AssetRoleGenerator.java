package com.futuredyme.Sandbox.GeneratorsV2;


import com.futuredyme.Dto.Generic.Secondary.AssetDto;
import com.futuredyme.Dto.Generic.Types.AssetRoleTypeDto;
import com.futuredyme.Dto.Generic.Types.AssetTypeDto;
import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.ServiceLayers.Repositories.AssetRepository;
import com.futuredyme.Entities.Asset.AssetType;
import com.futuredyme.Entities.Roles.Asset.AssetRole;
import com.futuredyme.Entities.Roles.Asset.AssetRoleType;
import com.futuredyme.Entities.Roles.Asset.AssetRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.ServiceLayers.Repositories.AssetRoleWorkTaskSuitabilityRepository;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.ServiceLayers.Repositories.AssetRoleRepository;
import com.futuredyme.ServiceLayers.V2.Services.Asset.AssetRoleTypeService;
import com.futuredyme.ServiceLayers.V2.Services.Asset.AssetService;
import com.futuredyme.ServiceLayers.V2.Services.Asset.AssetTypeService;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeDomainService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.WorkTaskTypeService;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;


@Component
public class AssetRoleGenerator {
    private final AssetRoleRepository assetRoleRepository;
    private final AssetRoleWorkTaskSuitabilityRepository assetRoleTypeWorkTaskTypeSuitabilityRepository;
    private final AssetRoleTypeService assetRoleTypeService;
    private final AssetRepository assetRepository;
    private final AssetTypeService assetTypeService;
    private final KnowledgeDomainService knowledgeDomainService;
    private final WorkTaskTypeService workTaskTypeService;
    private final AssetService assetService;

    public AssetRoleGenerator(AssetRoleTypeService assetRoleTypeService, KnowledgeDomainService knowledgeDomainService, AssetRoleRepository assetRoleRepository, AssetRoleWorkTaskSuitabilityRepository assetRoleTypeWorkTaskTypeSuitabilityRepository1, AssetRepository assetRepository, AssetTypeService assetTypeService, WorkTaskTypeService workTaskTypeService, AssetService assetService) {
        this.assetRoleTypeService = assetRoleTypeService;
        this.knowledgeDomainService = knowledgeDomainService;
        this.assetRoleRepository = assetRoleRepository;
        this.assetRoleTypeWorkTaskTypeSuitabilityRepository = assetRoleTypeWorkTaskTypeSuitabilityRepository1;
        this.assetRepository = assetRepository;
        this.assetTypeService = assetTypeService;
        this.workTaskTypeService = workTaskTypeService;
        this.assetService = assetService;
    }

    public List<AssetRole> generateRoles(Integer howMany, Long knowledgeDomainId, String assetRoleTypeName, Boolean isMoveable, String assetTypeName) {
        
        // Retrieve existing data context
        KnowledgeDomain knowledgeDomain = knowledgeDomainService.getEntityById(knowledgeDomainId);
        AssetType assetType = assetTypeService.getOrCreateEntity(new AssetTypeDto(null, assetTypeName, isMoveable));
        Function<Integer, Asset> integerAssetFunction = (Integer i) -> {
            AssetDto assetDto = new AssetDto(null, knowledgeDomain.getName() + " " + assetTypeName + " " +  i, assetType.getId(), assetType.getName(), assetType.getMoveable(), null, 0);
            return assetService.getOrCreateEntity(assetDto);
        };

        AssetRoleType namedRoleType = assetRoleTypeService.getOrCreateEntity(new AssetRoleTypeDto(null, assetRoleTypeName));
        Function<Asset, AssetRole> roleFromAsset = getRoleFromAssetFunction(namedRoleType).andThen(assetRole -> {
            assetRole.setName(knowledgeDomain.getName() + " " + assetRole.getType().getName());
            return assetRole;
        });
        RoleSuitabilityGenerator<Asset, AssetRole, AssetRoleTypeWorkTaskTypeSuitability> roleSuitabilityGenerator = getRoleGenerator(namedRoleType, roleFromAsset, integerAssetFunction);


        List<AssetRole> assetRoles = roleSuitabilityGenerator.generateRoles(howMany, knowledgeDomainId);
        return assetRoles;
    }

    @NotNull
    private static Function<Asset, AssetRole> getRoleFromAssetFunction(AssetRoleType namedRoleType) {
        return (asset) -> new AssetRole(asset,null, namedRoleType);
    }

    @NotNull
    private RoleSuitabilityGenerator<Asset, AssetRole, AssetRoleTypeWorkTaskTypeSuitability> getRoleGenerator(AssetRoleType namedRoleType, Function<Asset, AssetRole> roleFromAsset, Function<Integer, Asset> integerAssetFunction) {
        CurriedNamedRoleType<Asset, AssetRoleTypeWorkTaskTypeSuitability> roleTypeSuitabilityFunction = getCurriedRoleTypeSuitabilityFunction(namedRoleType);

        // Create availabilities consumer
        Consumer<List<AssetRole>> postCreationConsumer = getPostCreationConsumer();

        return new RoleSuitabilityGenerator<>(
                assetRoleRepository,
                assetRoleTypeWorkTaskTypeSuitabilityRepository,
                integerAssetFunction,
                roleTypeSuitabilityFunction,
                roleFromAsset,
                postCreationConsumer,
                knowledgeDomainService,
                workTaskTypeService
        );
    }

    @NotNull
    private Consumer<List<AssetRole>> getPostCreationConsumer() {

        return (assetRolesSaved) -> {

        };
    }


    @NotNull
    private Function<WorkTaskType, AssetRoleTypeWorkTaskTypeSuitability> getSuitabilityFunction(Asset asset, AssetRoleType namedRoleType) {
        return (workTaskType -> {
            AssetRoleTypeWorkTaskTypeSuitability suitability = new AssetRoleTypeWorkTaskTypeSuitability(
                    asset, // base entity - same on each loop
                    namedRoleType, // reference 1 - same on each loop
                    workTaskType // reference 2
            );
            suitability.setRating(4F);
            return suitability;
        });
    }

    private CurriedNamedRoleType<Asset, AssetRoleTypeWorkTaskTypeSuitability> getCurriedRoleTypeSuitabilityFunction(AssetRoleType namedRoleType) {
        return (Asset asset) -> getSuitabilityFunction(asset, namedRoleType);
    }
    


}
