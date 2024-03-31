package com.futuredyme.ServiceLayers.Services.Academic;

import com.futuredyme.Data.Generic.Interfaces.Identifiable;
import com.futuredyme.Data.Generic.Interfaces.SelfSerializing;
import com.futuredyme.Data.Generic.MetaData.CircularHierarchyException;
import com.futuredyme.Data.Generic.Physical.Asset.*;
import com.futuredyme.Data.Generic.Roles.Asset.AssetRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Data.Generic.Roles.Asset.AssetRoleWorkTaskSuitabilityRepository;
import com.futuredyme.Sandbox.CoreTypes.AssetTypes;
import com.futuredyme.ServiceLayers.Dto.Generic.*;
import com.futuredyme.ServiceLayers.Dto.Interfaces.DtoWrapper;
import com.futuredyme.ServiceLayers.Dto.Utils.GraphDtoUpdater;
import com.futuredyme.ServiceLayers.Dto.Utils.IntersectionTableDtoBuilder;
import com.futuredyme.ServiceLayers.Repositories.PartyRepository;
import com.futuredyme.ServiceLayers.Dto.Utils.GraphDtoBuilder;
import com.futuredyme.ServiceLayers.Dto.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.Services.Utils.CreateEntityFromDto;
import com.futuredyme.ServiceLayers.Specifications.AssetRoleWorkTaskSuitabilitySpec;
import org.hibernate.Session;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class PremisesService {

    private final AssetRepository assetRepository;

    private final AssetClosureRepository assetClosureRepository;
    private final AssetTypeRepository assetTypeRepository;
    private final PartyRepository partyRepository;
    private final AssetRoleWorkTaskSuitabilityRepository assetRoleWorkTaskSuitabilityRepository;

    private final IntersectionTableDtoBuilder<Asset, Long, AssetRoleTypeWorkTaskTypeSuitability, AssetRoleWorkTaskSuitabilityDto> intersectionTableDtoBuilder = new IntersectionTableDtoBuilder<>();
    private GraphDtoUpdater<Asset, AssetClosure, AssetDto> graphDtoUpdater;

    public PremisesService(AssetRepository assetRepository,
                           AssetClosureRepository assetClosureRepository, AssetTypeRepository assetTypeRepository,
                           PartyRepository partyRepository,
                           AssetRoleWorkTaskSuitabilityRepository assetRoleWorkTaskSuitabilityRepository) {
        this.assetRepository = assetRepository;
        this.assetClosureRepository = assetClosureRepository;
        this.assetTypeRepository = assetTypeRepository;
        this.partyRepository = partyRepository;
        this.assetRoleWorkTaskSuitabilityRepository = assetRoleWorkTaskSuitabilityRepository;
        graphDtoUpdater = new GraphDtoUpdater<>(assetClosureRepository, assetRepository, this::createNewAssetsFromDtoList, this::updateAssets);
    }

    private Map<Long, Asset> createNewAssetsFromDtoList(List<AssetDto> assetDtoList) {
        return CreateEntityFromDto.createEntitiesWithType(
                assetDtoList,
                assetTypeRepository,
                AssetDto::assetTypeId,
                assetDto -> new Asset(assetDto.name()),
                Asset::setAssetType
        );
    }



    @Transactional
    public GraphDto<AssetDto> getPremises() {

        AssetType premises = assetTypeRepository.findByName(AssetTypes.PREMISES_ASSET_TYPE_NAME);

        List<AssetType> list = premises.getClosuresAsParent().stream().map(AssetTypeClosure::getChild).toList();

        List<Asset> byAssetTypeIn = assetRepository.findByAssetTypeIn(list);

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
        Set<AssetRoleTypeWorkTaskTypeSuitability> modifiedSuitabilities = new HashSet<>();
        for (Asset asset : allById) {
            boolean assetModified = false;
            AssetDto assetDto = idToDtoMap.get(asset.getId());
            Long assetTypeIdFromDto = assetDto.assetTypeId();
            if (!assetTypeIdFromDto.equals(asset.getAssetType().getId())) {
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
            List<AssetRoleTypeWorkTaskTypeSuitability> assetRoleWorkTaskSuitabilities = asset.getAssetRoleWorkTaskSuitabilities();
//            Map<Long, AssetRoleWorkTaskSuitabilityDto> suitabilityDtoMap = GraphFunctions.mapIdsToEntities(assetDto.assetRoleWorkTaskSuitabilities());
//            for (AssetRoleWorkTaskSuitability assetRoleWorkTaskSuitability : assetRoleWorkTaskSuitabilities) {
//                AssetRoleWorkTaskSuitabilityDto assetRoleWorkTaskSuitabilityDto = suitabilityDtoMap.get(assetRoleWorkTaskSuitability.getId());
//                if (assetRoleWorkTaskSuitabilityDto == null) continue;
//                Float updatedRating = assetRoleWorkTaskSuitabilityDto.getSuitabilityRating();
//                if (!updatedRating.equals(assetRoleWorkTaskSuitability.getSuitabilityRating())) {
//                    assetRoleWorkTaskSuitability.setSuitabilityRating(updatedRating);
//                    modifiedSuitabilities.add(assetRoleWorkTaskSuitability);
//                }
//            }
            if (assetModified) modifiedAssets.add(asset);
        }
        setFieldFromIdReference(partyOwnersNeeded, assetsNeedingOwnerUpdate, idToDtoMap, modifiedAssets, partyRepository, AssetDto::ownerId, Asset::setOwner);
        setFieldFromIdReference(assetTypesNeeded, assetsNeedingTypeUpdate, idToDtoMap, modifiedAssets, assetTypeRepository, AssetDto::assetTypeId, Asset::setAssetType);
//        assetRoleWorkTaskSuitabilityRepository.saveAll(modifiedSuitabilities);
        assetRepository.saveAllAndFlush(modifiedAssets);
        return allById;
    }

    private static <S extends SelfSerializing<S, U> & Identifiable<T>, T, U extends DtoWrapper<S, U>, V extends Identifiable<W>, W> void setFieldFromIdReference(Set<W> partyOwnersNeeded, Set<S> entitiesNeedingReferenceUpdate, @NotNull Map<T, U> idToDtoMap, Set<S> modifiedEntities, JpaRepository<V, W> vwJpaRepository, Function<U, W> referenceIdAccessor, BiConsumer<S, V> referenceSetter) {
        Map<W, V> longPartyMap = MappingFunctions.mapIdsToEntities(vwJpaRepository.findAllById(partyOwnersNeeded));
        for (S sEntity : entitiesNeedingReferenceUpdate) {
            U assetDto = idToDtoMap.get(sEntity.getId());
            V vEntity = longPartyMap.get(referenceIdAccessor.apply(assetDto));
            referenceSetter.accept(sEntity, vEntity);
            modifiedEntities.add(sEntity);
        }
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
    public IdReferencedIntersectionTableDto<Long, AssetRoleWorkTaskSuitabilityDto> getAssetRoleSuitabilitiesByIntersection(List<Long> assetIdList, List<Long> workTaskTypeIdList) {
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

        return intersectionTableDtoBuilder.buildTable(collect);

    }

    @Transactional
    public GraphDto<AssetDto> putGraphDto(GraphDtoPutRequestBody<AssetDto> graphDtoPutRequestBody) throws CircularHierarchyException {
        return graphDtoUpdater.putGraphDto(graphDtoPutRequestBody);
    }

    @Transactional
    public List<AssetRoleWorkTaskSuitabilityDto> patchAssetRoleSuitabilities(List<AssetRoleWorkTaskSuitabilityDto> assetRoleWorkTaskSuitabilityDtoList) {
        Map<Long, AssetRoleWorkTaskSuitabilityDto> suitabilityDtoMap = MappingFunctions.mapIdsToEntities(assetRoleWorkTaskSuitabilityDtoList);
        List<AssetRoleTypeWorkTaskTypeSuitability> allById = assetRoleWorkTaskSuitabilityRepository.findAllById(suitabilityDtoMap.keySet());
        for (AssetRoleTypeWorkTaskTypeSuitability assetRoleTypeWorkTaskTypeSuitability : allById) {
            AssetRoleWorkTaskSuitabilityDto assetRoleWorkTaskSuitabilityDto = suitabilityDtoMap.get(assetRoleTypeWorkTaskTypeSuitability.getId());
            assetRoleTypeWorkTaskTypeSuitability.setRating(assetRoleWorkTaskSuitabilityDto.getRating());
        }
        assetRoleWorkTaskSuitabilityRepository.flush();
        return allById.stream().map(AssetRoleTypeWorkTaskTypeSuitability::convertToDto).toList();
    }
}
