package com.futuredyme.ServiceLayers.Services.Academic;

import com.futuredyme.Entities.Closures.CircularHierarchyException;
import com.futuredyme.Entities.Physical.Asset.*;
import com.futuredyme.Entities.Roles.Asset.AssetRoleType;
import com.futuredyme.Entities.Roles.Asset.AssetRoleTypeRepository;
import com.futuredyme.Entities.Roles.Asset.AssetRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Roles.Asset.AssetRoleWorkTaskSuitabilityRepository;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Sandbox.CoreTypes.AssetTypes;
import com.futuredyme.Dto.Generic.Graph.GraphDto;
import com.futuredyme.Dto.Generic.Graph.GraphDtoPutRequestBody;
import com.futuredyme.Dto.Generic.Secondary.AssetDto;
import com.futuredyme.Dto.Generic.Tertiary.AssetRoleWorkTaskSuitabilityDto;
import com.futuredyme.ServiceLayers.Repositories.AssetClosureRepository;
import com.futuredyme.ServiceLayers.Services.Utils.GraphDtoUpdater;
import com.futuredyme.ServiceLayers.Services.Utils.IntersectionEntityHandler;
import com.futuredyme.ServiceLayers.Repositories.PartyRepository;
import com.futuredyme.ServiceLayers.Services.Utils.GraphDtoBuilder;
import com.futuredyme.ServiceLayers.Services.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.Repositories.WorkTaskTypeRepository;
import com.futuredyme.ServiceLayers.Services.Utils.Patch;
import com.futuredyme.ServiceLayers.Specifications.AssetRoleWorkTaskSuitabilitySpec;
import org.hibernate.Session;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.BiFunction;
import java.util.stream.Collectors;

import static com.futuredyme.ServiceLayers.Services.Utils.MappingFunctions.TRANSIENT_ID_OFFSET;
import static com.futuredyme.ServiceLayers.Services.Generic.ProviderRoleServiceV1.ROLE_TYPE_ID_OF_TEACHER_OR_CLASSROOM;

@Service
public class PremisesService {

    private final AssetRepository assetRepository;

    private final AssetClosureRepository assetClosureRepository;
    private final AssetTypeRepository assetTypeRepository;
    private final PartyRepository partyRepository;
    private final AssetRoleWorkTaskSuitabilityRepository assetRoleWorkTaskSuitabilityRepository;

    private final IntersectionEntityHandler<Asset, Long, AssetRoleTypeWorkTaskTypeSuitability, AssetRoleWorkTaskSuitabilityDto, WorkTaskType, Long> intersectionEntityHandler;
    private GraphDtoUpdater<Asset, AssetClosure, AssetDto> graphDtoUpdater;
    private final AssetRoleTypeRepository assetRoleTypeRepository;

    public PremisesService(AssetRepository assetRepository,
                           AssetClosureRepository assetClosureRepository, AssetTypeRepository assetTypeRepository,
                           PartyRepository partyRepository,
                           AssetRoleWorkTaskSuitabilityRepository assetRoleWorkTaskSuitabilityRepository,
                           WorkTaskTypeRepository workTaskTypeRepository,
                           AssetRoleTypeRepository assetRoleTypeRepository) {
        this.assetRepository = assetRepository;
        this.assetClosureRepository = assetClosureRepository;
        this.assetTypeRepository = assetTypeRepository;
        this.partyRepository = partyRepository;
        this.assetRoleWorkTaskSuitabilityRepository = assetRoleWorkTaskSuitabilityRepository;
        graphDtoUpdater = new GraphDtoUpdater<>(assetClosureRepository, assetRepository, this::createNewAssetsFromDtoList, this::updateAssets);
        intersectionEntityHandler = new IntersectionEntityHandler<>(assetRepository, workTaskTypeRepository, assetRoleWorkTaskSuitabilityRepository);
        this.assetRoleTypeRepository = assetRoleTypeRepository;
    }

    private Boolean columnAlignmentBiPredicate(WorkTaskType workTaskType, AssetRoleTypeWorkTaskTypeSuitability assetRoleTypeWorkTaskTypeSuitability) {
        return assetRoleTypeWorkTaskTypeSuitability.getWorkTaskType().equals(workTaskType);
    }

    // TODO Fix broken reference!
    private Map<AssetDto, Asset> createNewAssetsFromDtoList(List<AssetDto> assetDtoList) {
        return new HashMap<>();
//        return CreateEntityFromDto.createEntitiesWithType(
//                assetDtoList,
//                assetTypeRepository,
//                AssetDto::assetTypeId,
//                assetDto -> new Asset(assetDto),
//                Asset::setType,
//
//        );
    }



    /**
     * Could apply to any asset with a parameter for assetType.
     * */
    @Transactional
    public GraphDto<AssetDto> getPremisesGraph() {

        AssetType premises = assetTypeRepository.findByName(AssetTypes.PREMISES_ASSET_TYPE_NAME);

        List<AssetType> list = premises.getClosuresAsParent().stream().map(AssetTypeClosure::getChild).toList();

        List<Asset> byAssetTypeIn = assetRepository.findByTypeIn(list);

        GraphDtoBuilder<Asset, AssetClosure, AssetDto> ncwGraphDtoBuilder = new GraphDtoBuilder<>();

        return ncwGraphDtoBuilder.getExhaustiveGraphDto(byAssetTypeIn);
    }

    public static Asset getAsset(Session session, String assetName) {
        return session.createSelectionQuery("from Asset ag " +
                        "where ag.name = :name", Asset.class)
                .setParameter("name", assetName)
                .uniqueResult();
    }



    public static AssetType getAssetType(Session session, String assetTypeName) {
        return session.createSelectionQuery("from AssetType at " +
                "where at.name = :assetTypeName", AssetType.class)
                .setParameter("assetTypeName", assetTypeName)
                .uniqueResult();
    }

    @Transactional
    public List<AssetDto> patchPremises(List<AssetDto> assetDtoList) {
        List<Asset> allById = updateAssets(assetDtoList);

        return allById.stream().map(Asset::convertToDto).toList();
    }

    @NotNull
    private List<Asset> updateAssets(List<AssetDto> assetDtoList) {
        @NotNull Map<Long, AssetDto> idToDtoMap = MappingFunctions.mapIdsToEntities(assetDtoList);
        List<Asset> allById = assetRepository.findAllById(idToDtoMap.keySet());
        Set<Asset> modifiedAssets = new HashSet<>();
        Set<Long> assetTypesNeeded = new HashSet<>();
        Set<Asset> assetsNeedingTypeUpdate = new HashSet<>();
        Set<Long> partyOwnersNeeded = new HashSet<>();
        Set<Asset> assetsNeedingOwnerUpdate = new HashSet<>();
        for (Asset asset : allById) {
            boolean assetModified = false;
            AssetDto assetDto = idToDtoMap.get(asset.getId());
            Long assetTypeIdFromDto = assetDto.assetTypeId();
            if (!assetTypeIdFromDto.equals(asset.getType().getId())) {
                assetTypesNeeded.add(assetTypeIdFromDto);
                assetsNeedingTypeUpdate.add(asset);
            }
            String nameFromDto = assetDto.name();
            if (!asset.getName().equals(nameFromDto)) {
                asset.setName(nameFromDto);
                assetModified = true;
            }
            Long ownerIdFromDto = assetDto.ownerId();
            if (!ownerIdFromDto.equals(asset.getOwner().getId())) {
                partyOwnersNeeded.add(ownerIdFromDto);
                assetsNeedingOwnerUpdate.add(asset);
            }

            if (assetModified) modifiedAssets.add(asset);
        }
        Patch.setFieldFromIdReference(partyOwnersNeeded, assetsNeedingOwnerUpdate, idToDtoMap, partyRepository, AssetDto::ownerId, Asset::setOwner);
        Patch.setFieldFromIdReference(assetTypesNeeded, assetsNeedingTypeUpdate, idToDtoMap, assetTypeRepository, AssetDto::assetTypeId, Patch::patchTypeOfEntity);
        modifiedAssets.addAll(assetsNeedingOwnerUpdate);
        modifiedAssets.addAll(assetsNeedingTypeUpdate);
        assetRepository.saveAllAndFlush(modifiedAssets);
        return allById;
    }

    @Transactional
    public GraphDto<AssetDto> getPremisesGraphByRootId(Long id) {
        Optional<Asset> byName = assetRepository.findById(id);
        if (byName.isEmpty()) return null;
        Asset assetRoot = byName.get();
        GraphDtoBuilder<Asset, AssetClosure, AssetDto> graphDtoBuilder = new GraphDtoBuilder<>();
        return graphDtoBuilder.getGraphFromRoot(assetRoot);
    }

    /**
     * The returned lists are sorted to match the order of the incoming ID list for Suitabilities.
     * */
    @Transactional(readOnly = true)
    public Map<Long, List<AssetRoleWorkTaskSuitabilityDto>> getAssetRoleSuitabilitiesByIntersection(List<Long> assetIdList, List<Long> workTaskTypeIdList) {
        final AssetRoleType byId = assetRoleTypeRepository.findById(ROLE_TYPE_ID_OF_TEACHER_OR_CLASSROOM).orElseThrow();
        final AtomicLong transientIdCounter = new AtomicLong(TRANSIENT_ID_OFFSET);


        Specification<AssetRoleTypeWorkTaskTypeSuitability> spec = Specification.where(null);
        spec = spec.and(AssetRoleWorkTaskSuitabilitySpec.hasAssetIdIn(new HashSet<>((assetIdList))))
                   .and(AssetRoleWorkTaskSuitabilitySpec.hasWorkTaskTypeIdIn(new HashSet<>(workTaskTypeIdList)));
        List<AssetRoleTypeWorkTaskTypeSuitability> all = assetRoleWorkTaskSuitabilityRepository.findAll(spec);
        Map<Asset, List<AssetRoleTypeWorkTaskTypeSuitability>> collect = all.stream()
                .collect(Collectors.groupingBy(AssetRoleTypeWorkTaskTypeSuitability::getAsset))
                .entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue()
                                .stream()
                                .sorted(Comparator.comparingInt(suitability -> workTaskTypeIdList.indexOf(suitability.getWorkTaskType().getId())))
                                .toList()
        ));

        BiFunction<WorkTaskType, Asset, AssetRoleTypeWorkTaskTypeSuitability> intersectionMapper = ((workTaskType, asset) -> {
            AssetRoleTypeWorkTaskTypeSuitability assetRoleTypeWorkTaskTypeSuitability = new AssetRoleTypeWorkTaskTypeSuitability(asset, byId, workTaskType);
            assetRoleTypeWorkTaskTypeSuitability.setRating(0F);
            assetRoleTypeWorkTaskTypeSuitability.setId(transientIdCounter.incrementAndGet());
            return assetRoleTypeWorkTaskTypeSuitability;
        });

        return intersectionEntityHandler.buildTable(collect, assetIdList, workTaskTypeIdList, intersectionMapper);

    }

    @Transactional
    public GraphDto<AssetDto> putGraphDto(GraphDtoPutRequestBody<AssetDto> graphDtoPutRequestBody) throws CircularHierarchyException {
        return graphDtoUpdater.putGraphDto(graphDtoPutRequestBody);
    }

    @Transactional
    public List<AssetRoleWorkTaskSuitabilityDto> patchAssetRoleSuitabilities(List<AssetRoleWorkTaskSuitabilityDto> dtoList) {
        Map<Boolean, List<AssetRoleWorkTaskSuitabilityDto>> isExistingPartitionMap = dtoList.stream().collect(Collectors.partitioningBy(dto -> dto.getId() < TRANSIENT_ID_OFFSET));
        List<AssetRoleWorkTaskSuitabilityDto> list = isExistingPartitionMap.get(false).stream().filter(dto -> dto.getRating() > 0).distinct().toList();
        final AssetRoleType assetRoleType = assetRoleTypeRepository.findById(ROLE_TYPE_ID_OF_TEACHER_OR_CLASSROOM).orElseThrow();
        BiFunction<WorkTaskType, Asset, AssetRoleTypeWorkTaskTypeSuitability> intersectionMapper = (workTaskType, asset) -> new AssetRoleTypeWorkTaskTypeSuitability(asset, assetRoleType, workTaskType);

        List<AssetRoleWorkTaskSuitabilityDto> newEntitiesFromDtoList = intersectionEntityHandler.createIntersectionEntitiesFromDtoList(
                list,
                intersectionMapper,
                this::patchAssetRoleSuitability
        );
        List<AssetRoleWorkTaskSuitabilityDto> assetRoleWorkTaskSuitabilityDtos = isExistingPartitionMap.get(true);
        Map<Long, AssetRoleWorkTaskSuitabilityDto> longProviderRoleTypeWorkTaskTypeSuitabilityDtoMap = MappingFunctions.mapIdsToEntities(assetRoleWorkTaskSuitabilityDtos);
        List<AssetRoleTypeWorkTaskTypeSuitability> allById = assetRoleWorkTaskSuitabilityRepository.findAllById(longProviderRoleTypeWorkTaskTypeSuitabilityDtoMap.keySet());
        for (AssetRoleTypeWorkTaskTypeSuitability workTaskTypeSuitability : allById) {
            patchAssetRoleSuitability(workTaskTypeSuitability, longProviderRoleTypeWorkTaskTypeSuitabilityDtoMap.get(workTaskTypeSuitability.getId()));
        }
        List<AssetRoleWorkTaskSuitabilityDto> updatedDtoList = allById.stream().map(AssetRoleTypeWorkTaskTypeSuitability::convertToDto).toList();
        assetRoleWorkTaskSuitabilityRepository.flush();
        List<AssetRoleWorkTaskSuitabilityDto> allPatchedDtoList = new ArrayList<>(updatedDtoList);
        allPatchedDtoList.addAll(newEntitiesFromDtoList);
        return allPatchedDtoList;
    }

    private void patchAssetRoleSuitability(AssetRoleTypeWorkTaskTypeSuitability assetRoleTypeWorkTaskTypeSuitability, AssetRoleWorkTaskSuitabilityDto assetRoleWorkTaskSuitabilityDto) {
        assetRoleTypeWorkTaskTypeSuitability.setRating(assetRoleWorkTaskSuitabilityDto.getRating());
    }


}
