package com.futuredyme.ServiceLayers.V2.Services.Schedules;

import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Roles.Asset.AssetRole;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Roles.ResourceWithAvailability;
import com.futuredyme.EntityViews.Asset.IndividualClassificationsOnAssetRoleSuitability;
import com.futuredyme.EntityViews.Asset.IndividualClassificationsOnAssetRoleSuitabilityRepository;
import com.futuredyme.EntityViews.Asset.RelevantAssetRoleSuitability;
import com.futuredyme.EntityViews.Asset.RelevantAssetRoleSuitabilityRepository;
import com.futuredyme.EntityViews.Party.IndividualClassificationsOnProviderRoleSuitability;
import com.futuredyme.EntityViews.Party.RelevantProviderRoleSuitability;
import com.futuredyme.EntityViews.ResourceRequirementItemWithClassification;
import com.futuredyme.EntityViews.ResourceRoleSuitability;
import com.futuredyme.Scheduling.Cache.ScheduleBuildConstraintsCache;
import com.futuredyme.ServiceLayers.Repositories.AssetRepository;
import com.futuredyme.ServiceLayers.Repositories.IndividualClassificationsOnProviderRoleSuitabilityRepository;
import com.futuredyme.ServiceLayers.Repositories.PartyRepository;
import com.futuredyme.ServiceLayers.Repositories.RelevantProviderRoleSuitabilityRepository;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ScheduleConstraintService {

    private final RelevantProviderRoleSuitabilityRepository relevantProviderRoleSuitabilityRepository;
    private final PartyRepository partyRepository;
    private final RelevantAssetRoleSuitabilityRepository relevantAssetRoleSuitabilityRepository;
    private final AssetRepository assetRepository;
    private final IndividualClassificationsOnProviderRoleSuitabilityRepository individualClassificationsOnProviderRoleSuitabilityRepository;
    private final IndividualClassificationsOnAssetRoleSuitabilityRepository individualClassificationsOnAssetRoleSuitabilityRepository;

    public ScheduleConstraintService(RelevantProviderRoleSuitabilityRepository relevantProviderRoleSuitabilityRepository, PartyRepository partyRepository, RelevantAssetRoleSuitabilityRepository relevantAssetRoleSuitabilityRepository, AssetRepository assetRepository, IndividualClassificationsOnProviderRoleSuitabilityRepository individualClassificationsOnProviderRoleSuitabilityRepository,
                                     IndividualClassificationsOnAssetRoleSuitabilityRepository individualClassificationsOnAssetRoleSuitabilityRepository) {
        this.relevantProviderRoleSuitabilityRepository = relevantProviderRoleSuitabilityRepository;
        this.partyRepository = partyRepository;
        this.relevantAssetRoleSuitabilityRepository = relevantAssetRoleSuitabilityRepository;
        this.assetRepository = assetRepository;
        this.individualClassificationsOnProviderRoleSuitabilityRepository = individualClassificationsOnProviderRoleSuitabilityRepository;
        this.individualClassificationsOnAssetRoleSuitabilityRepository = individualClassificationsOnAssetRoleSuitabilityRepository;
    }

    public ScheduleBuildConstraintsCache<ProviderRole> getProviderConstraintsCache(List<Long> workTaskTypeIdList) {
        List<RelevantProviderRoleSuitability> suitabilities = relevantProviderRoleSuitabilityRepository.findByWorkTaskTypeIdIn(workTaskTypeIdList);
        Set<Long> partyIdSet = getBaseEntityIdSet(suitabilities);
        List<Party> partyList = partyRepository.findAllById(partyIdSet);
        List<IndividualClassificationsOnProviderRoleSuitability> classifications = individualClassificationsOnProviderRoleSuitabilityRepository.findByWorkTaskTypeIdIn(workTaskTypeIdList);
        return getBuildConstraintsCache(partyList, suitabilities, classifications);
    }

    public ScheduleBuildConstraintsCache<AssetRole> getAssetConstraintsCache(List<Long> workTaskTypeIdList) {
        List<RelevantAssetRoleSuitability> assetRoleSuitabilityList = relevantAssetRoleSuitabilityRepository.findByWorkTaskTypeIdIn(workTaskTypeIdList);
        Set<Long> baseEntityIdSet = getBaseEntityIdSet(assetRoleSuitabilityList);
        List<Asset> assetList = assetRepository.findAllById(baseEntityIdSet);
        List<IndividualClassificationsOnAssetRoleSuitability> classifications = individualClassificationsOnAssetRoleSuitabilityRepository.findByWorkTaskTypeIdIn(workTaskTypeIdList);
        return getBuildConstraintsCache(assetList, assetRoleSuitabilityList, classifications);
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
