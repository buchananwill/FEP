package com.futuredyme.ServiceLayers.V2.Services.Schedules;

import com.futuredyme.Entities.Roles.Asset.AssetRole;
import com.futuredyme.Entities.Roles.Asset.AssetRoleAvailability;
import com.futuredyme.Entities.Roles.Asset.AssetRoleAvailabilityRepository;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Roles.Party.Provider.RoleAvailability;
import com.futuredyme.Entities.Roles.ResourceWithAvailability;
import com.futuredyme.EntityViews.*;
import com.futuredyme.EntityViews.Asset.IndividualClassificationsOnAssetRoleSuitability;
import com.futuredyme.EntityViews.Asset.IndividualClassificationsOnAssetRoleSuitabilityRepository;
import com.futuredyme.EntityViews.Asset.RelevantAssetRoleSuitability;
import com.futuredyme.EntityViews.Asset.RelevantAssetRoleSuitabilityRepository;
import com.futuredyme.EntityViews.Party.IndividualClassificationsOnProviderRoleSuitability;
import com.futuredyme.EntityViews.Party.RelevantProviderRoleSuitability;
import com.futuredyme.EntityViews.Party.ResourceRequirementItemWithoutIndex;
import com.futuredyme.Scheduling.Cache.ScheduleBuildConstraintsCache;
import com.futuredyme.Scheduling.Cache.WorkTaskTypeClassificationBasedCache;
import com.futuredyme.ServiceLayers.Repositories.*;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ScheduleConstraintService {

    private final RelevantProviderRoleSuitabilityRepository relevantProviderRoleSuitabilityRepository;
    private final RelevantAssetRoleSuitabilityRepository relevantAssetRoleSuitabilityRepository;
    private final IndividualClassificationsOnProviderRoleSuitabilityRepository individualClassificationsOnProviderRoleSuitabilityRepository;
    private final IndividualClassificationsOnAssetRoleSuitabilityRepository individualClassificationsOnAssetRoleSuitabilityRepository;
    private final ProviderRoleAvailabilityRepository providerRoleAvailabilityRepository;
    private final AssetRoleAvailabilityRepository assetRoleAvailabilityRepository;

    public ScheduleConstraintService(RelevantProviderRoleSuitabilityRepository relevantProviderRoleSuitabilityRepository, RelevantAssetRoleSuitabilityRepository relevantAssetRoleSuitabilityRepository, IndividualClassificationsOnProviderRoleSuitabilityRepository individualClassificationsOnProviderRoleSuitabilityRepository,
                                     IndividualClassificationsOnAssetRoleSuitabilityRepository individualClassificationsOnAssetRoleSuitabilityRepository,
                                     ProviderRoleAvailabilityRepository providerRoleAvailabilityRepository, AssetRoleAvailabilityRepository assetRoleAvailabilityRepository) {
        this.relevantProviderRoleSuitabilityRepository = relevantProviderRoleSuitabilityRepository;
        this.relevantAssetRoleSuitabilityRepository = relevantAssetRoleSuitabilityRepository;
        this.individualClassificationsOnProviderRoleSuitabilityRepository = individualClassificationsOnProviderRoleSuitabilityRepository;
        this.individualClassificationsOnAssetRoleSuitabilityRepository = individualClassificationsOnAssetRoleSuitabilityRepository;
        this.providerRoleAvailabilityRepository = providerRoleAvailabilityRepository;
        this.assetRoleAvailabilityRepository = assetRoleAvailabilityRepository;
    }

    public ScheduleBuildConstraintsCache<ProviderRole> getProviderConstraintsCache(WorkTaskTypeClassificationBasedCache typeClassificationBasedCache) {
        Collection<Long> workTaskTypeIdList = typeClassificationBasedCache.getWorkTaskTypeIdList();
        List<RelevantProviderRoleSuitability> suitabilities = relevantProviderRoleSuitabilityRepository.findByWorkTaskTypeIdIn(workTaskTypeIdList);
        List<IndividualClassificationsOnProviderRoleSuitability> classifications = individualClassificationsOnProviderRoleSuitabilityRepository.findByWorkTaskTypeIdIn(workTaskTypeIdList);
        Function<ResourceRoleSuitabilityWithoutIndex<ProviderRole>, GenericRoleSuitabilityItem<ProviderRole>> suitabilityItemFunction = GenericRoleSuitabilityItem.getFactoryFunction(typeClassificationBasedCache);
        List<GenericRoleSuitabilityItem<ProviderRole>> list = suitabilities.stream().map(suitabilityItemFunction).toList();
        Set<Long> partyIdSet = getBaseEntityIdSet(list);
        List<GenericResourceWithAvailability<ProviderRole>> genericResourceWithAvailabilityList = getGenericResourceWithAvailabilityList(providerRoleAvailabilityRepository.findByParty_IdIn(partyIdSet));
        Function<ResourceRequirementItemWithoutIndex, ResourceRequirementItemWithClassification<ProviderRole>> factoryFunction = GenericResourceRequirementItem.getFactoryFunction(typeClassificationBasedCache);
        List<ResourceRequirementItemWithClassification<ProviderRole>> list1 = classifications.stream().map(factoryFunction).toList();
        return getBuildConstraintsCache(genericResourceWithAvailabilityList, list, list1);
    }

    public ScheduleBuildConstraintsCache<AssetRole> getAssetConstraintsCache(WorkTaskTypeClassificationBasedCache typeClassificationBasedCache) {
        Collection<Long> workTaskTypeIdList = typeClassificationBasedCache.getWorkTaskTypeIdList();
        List<RelevantAssetRoleSuitability> assetRoleSuitabilityList = relevantAssetRoleSuitabilityRepository.findByWorkTaskTypeIdIn(workTaskTypeIdList);
        List<IndividualClassificationsOnAssetRoleSuitability> classifications = individualClassificationsOnAssetRoleSuitabilityRepository.findByWorkTaskTypeIdIn(workTaskTypeIdList);
        Function<ResourceRoleSuitabilityWithoutIndex<AssetRole>, GenericRoleSuitabilityItem<AssetRole>> factoryFunction = GenericRoleSuitabilityItem.getFactoryFunction(typeClassificationBasedCache);
        List<GenericRoleSuitabilityItem<AssetRole>> list = assetRoleSuitabilityList.stream().map(factoryFunction).toList();
        Set<Long> baseEntityIdSet = getBaseEntityIdSet(list);
        List<AssetRoleAvailability> roleAvailabilityList = assetRoleAvailabilityRepository.findByAsset_IdIn(baseEntityIdSet);
        List<GenericResourceWithAvailability<AssetRole>> genericResourceWithAvailabilityList = getGenericResourceWithAvailabilityList(roleAvailabilityList);
        Function<ResourceRequirementItemWithoutIndex, ResourceRequirementItemWithClassification<AssetRole>> factoryFunction2 = GenericResourceRequirementItem.getFactoryFunction(typeClassificationBasedCache);
        List<ResourceRequirementItemWithClassification<AssetRole>> list2 = classifications.stream().map(factoryFunction2).toList();
        return getBuildConstraintsCache(genericResourceWithAvailabilityList, list, list2);
    }

    private static <T> @NotNull List<GenericResourceWithAvailability<T>> getGenericResourceWithAvailabilityList(List<? extends RoleAvailability<T>> roleAvailabilityList) {
        return roleAvailabilityList.stream()
                .map(GenericRoleAvailability::create)
                .collect(Collectors.groupingBy(GenericRoleAvailability::getBaseEntityId))
                .entrySet()
                .stream().
                map(GenericResourceWithAvailability::extract)
                .toList();
    }

    private static <T> @NotNull ScheduleBuildConstraintsCache<T> getBuildConstraintsCache(List<? extends ResourceWithAvailability<T>> resourceList, List<? extends ResourceRoleSuitability<T>> suitabilities, List<? extends ResourceRequirementItemWithClassification<T>> classifications) {
        Map<Long, ResourceWithAvailability<T>> idToBaseResourceMap = getIdToResourceMap(new ArrayList<>(resourceList));
        Map<Integer, List<ResourceRoleSuitability<T>>> workTaskTypeIndexToSuitabilityListMap = getWorkTaskTypeIndexToSuitabilityListMap(suitabilities);
        Map<Integer, List<ResourceRequirementItemWithClassification<T>>> workTaskTypeIdToRequirementListMap = getWorkTaskTypeIdToRequirementListMap(classifications);

        return new ScheduleBuildConstraintsCache<>(workTaskTypeIndexToSuitabilityListMap, idToBaseResourceMap, workTaskTypeIdToRequirementListMap);
    }

    private static <T> @NotNull Map<Integer, List<ResourceRequirementItemWithClassification<T>>> getWorkTaskTypeIdToRequirementListMap(List<? extends ResourceRequirementItemWithClassification<T>> classifications) {
        return classifications.stream().collect(Collectors.groupingBy(ResourceRequirementItemWithClassification::getWorkTaskTypeIndex));
    }

    private static <T> @NotNull Map<Long, ResourceWithAvailability<T>> getIdToResourceMap(List<ResourceWithAvailability<T>> resourceList) {
        return MappingFunctions.mapIdsToEntities(resourceList);
    }

    private static @NotNull Set<Long> getBaseEntityIdSet(List<? extends ResourceRoleSuitability<?>> suitabilities) {
        return suitabilities.stream().map(ResourceRoleSuitability::getBaseResourceId).collect(Collectors.toSet());
    }

    private static <T> @NotNull Map<Integer, List<ResourceRoleSuitability<T>>> getWorkTaskTypeIndexToSuitabilityListMap(List<? extends ResourceRoleSuitability<T>> suitabilities) {
        return suitabilities.stream()
                .collect(Collectors.groupingBy(ResourceRoleSuitability::getWorkTaskTypeIndex));
    }

}
