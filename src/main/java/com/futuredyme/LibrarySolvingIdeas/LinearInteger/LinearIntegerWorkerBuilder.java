package com.futuredyme.LibrarySolvingIdeas.LinearInteger;

import com.futuredyme.Algorithms.HungarianAuction.TaskElements.TaskBatch;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerPool;
import com.futuredyme.Algorithms.QueueTree.WorkerPoolManager;
import com.futuredyme.Dto.DataSummaries.DeliveryAllocationProjection;
import com.futuredyme.Dto.Generic.Tertiary.AssetRoleWorkTaskSuitabilityDto;
import com.futuredyme.Dto.Generic.Tertiary.ProviderRoleAvailabilityDto;
import com.futuredyme.Dto.Generic.Tertiary.ProviderRoleTypeWorkTaskTypeSuitabilityDto;
import com.futuredyme.EducationScheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.EducationScheduling.Cycle.CycleDomainFactory;
import com.futuredyme.EducationScheduling.Cycle.CycleWorkerGrouping;
import com.futuredyme.EducationScheduling.Cycle.WorkProjectSeriesFactory;
import com.futuredyme.EducationScheduling.Functions.TimetableQuery;
import com.futuredyme.EducationScheduling.ResourceTestSchedule.PartySpecificCycleWorker;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Physical.Asset.Asset;
import com.futuredyme.Entities.Roles.Asset.AssetRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Roles.AvailabilityCode;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleAvailability;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.ProviderRoleAvailabilityService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.Suitability.AssetRoleSuitabilityService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.Suitability.ProviderRoleSuitabilityService;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;

import static com.futuredyme.EducationScheduling.Boxes.BoxTools.OrgToCycleBoxAssigner.STANDARD_DOMAIN_SIZE;
import static com.futuredyme.Sandbox.CoreTypes.AssetTypes.CLASS_ROOM_ASSET_TYPE_NAME;

public class LinearIntegerWorkerBuilder  {

    private final ProviderRoleSuitabilityService providerRoleSuitabilityService;
    private final Map<WorkTaskType, List<DeliveryAllocationProjection>> workTaskTypeListMap;
    private final ProviderRoleAvailabilityService providerRoleAvailabilityService;
    private final TimetableQuery timetableQuery;
    private final AssetRoleSuitabilityService assetRoleSuitabilityService;
    private final List<WorkProjectSeriesFactory> factoryList;
    private Map<Party, List<ProviderRoleAvailability>> partyToAvailabilityListMap;
    private Map<Party, Set<WorkTaskType>> partyToWorkTaskTypeListMap;
    private List<Party> partyList;
    private Map<Asset, List<AssetRoleTypeWorkTaskTypeSuitability>> assetListMap;
    private List<Asset> assetList = new ArrayList<>();
    private List<Integer> dayIndexList;
    private Map<Integer, List<CycleSubspan>> dayToCycleSubspanListMap;
    private NoOverlapDomainBox noOverlapDomainBox;


    public LinearIntegerWorkerBuilder(ProviderRoleSuitabilityService providerRoleSuitabilityService, Map<TaskBatch<WorkProjectSeriesFactory, CycleWorkerGrouping>, WorkTaskType> batchWorkTaskTypeMap, Map<WorkTaskType, List<DeliveryAllocationProjection>> workTaskTypeListMap, ProviderRoleAvailabilityService providerRoleAvailabilityService, TimetableQuery timetableQuery, AssetRoleSuitabilityService assetRoleSuitabilityService, List<WorkProjectSeriesFactory> workProjectSeriesFactoryList) {
        this.providerRoleSuitabilityService = providerRoleSuitabilityService;
        this.workTaskTypeListMap = workTaskTypeListMap;
        this.providerRoleAvailabilityService = providerRoleAvailabilityService;
        this.timetableQuery = timetableQuery;
        this.assetRoleSuitabilityService = assetRoleSuitabilityService;
        this.factoryList = workProjectSeriesFactoryList;

        CycleDomainFactory cycleDomainFactory = new CycleDomainFactory(timetableQuery);
        Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> domains = cycleDomainFactory.createDomains(STANDARD_DOMAIN_SIZE);
        noOverlapDomainBox = new NoOverlapDomainBox(domains);

    }

    public void initRequiredWorkers() {
        List<ProviderRoleTypeWorkTaskTypeSuitabilityDto> exampleSuitablilityList = workTaskTypeListMap.keySet().stream().map(wtt -> new ProviderRoleTypeWorkTaskTypeSuitabilityDto.Builder()
                .workTaskTypeId(wtt.getId()).build()
        ).toList();
        List<ProviderRoleTypeWorkTaskTypeSuitability> suitabilityList = providerRoleSuitabilityService.getEntitiesFromDtoExampleList(exampleSuitablilityList);

        Map<Party, List<ProviderRoleTypeWorkTaskTypeSuitability>> partySuitabilityListMap = suitabilityList.stream().collect(Collectors.groupingBy(ProviderRoleTypeWorkTaskTypeSuitability::getParty));
        List<ProviderRoleAvailabilityDto> availabilityExampleList = partySuitabilityListMap.keySet().stream().map(party -> new ProviderRoleAvailabilityDto(null, null, party.getId(), null, AvailabilityCode.TRUE.ordinal())).toList();
        List<ProviderRoleAvailability> availabilities = providerRoleAvailabilityService.getEntitiesFromDtoExampleList(availabilityExampleList);

        partyToAvailabilityListMap = availabilities.stream().collect(Collectors.groupingBy(ProviderRoleAvailability::getParty));
        Set<Party> availabilityPartySet = new HashSet<>(partyToAvailabilityListMap.keySet());

        partyToWorkTaskTypeListMap = partySuitabilityListMap.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> entry.getValue().stream().map(ProviderRoleTypeWorkTaskTypeSuitability::getWorkTaskType).collect(Collectors.toSet())
        ));
        Set<Party> suitabilityPartySet = new HashSet<>(partyToWorkTaskTypeListMap.keySet());
        suitabilityPartySet.retainAll(availabilityPartySet);
        partyList = new ArrayList<>(suitabilityPartySet);
    }

    private void initDayTimetableMap() {
        Set<CycleSubspan> cycleSubspans = timetableQuery.getCycleSubspans();
        dayToCycleSubspanListMap = cycleSubspans.stream().collect(Collectors.groupingBy(CycleSubspan::getZeroIndexedCycleDay));
        dayIndexList = new ArrayList<>(dayToCycleSubspanListMap.keySet());
        dayIndexList.sort(Comparator.comparingInt(Integer::intValue));
    }

    public Map<String, Integer> getRoomSuitabilityMap() {
        if (assetListMap == null) {
            initRequiredAssets();
        }
        Map<Asset, Set<WorkTaskType>> collect = assetListMap.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> entry.getValue().stream().filter(suita -> suita.getRating() > 0).map(AssetRoleTypeWorkTaskTypeSuitability::getWorkTaskType).collect(Collectors.toSet())
        ));
        return getStringIntegerMap(collect, assetList, factoryList);
    }

    private void initRequiredAssets() {
        List<AssetRoleTypeWorkTaskTypeSuitability> assetSuitabilities = assetRoleSuitabilityService.getEntitiesFromDtoExampleList(
                List.of(
                        new AssetRoleWorkTaskSuitabilityDto(
                                null,
                                null,
                                CLASS_ROOM_ASSET_TYPE_NAME,
                                null,
                                null,
                                null,
                                null,
                                null
                        )));
        assetListMap = assetSuitabilities.stream().collect(Collectors.groupingBy(AssetRoleTypeWorkTaskTypeSuitability::getAsset));
        assetList = new ArrayList<>(assetListMap.keySet());
    }

    private static <Role> @NotNull Map<String, Integer> getStringIntegerMap(Map<Role, Set<WorkTaskType>> roleSetMap, List<Role> roleList, List<WorkProjectSeriesFactory> factoryList) {
        Map<String, Integer> responseMap = new HashMap<>();
        for (int wr = 0; wr < roleList.size(); wr++) { // wr = worker or room
            Role asset = roleList.get(wr);
            Set<WorkTaskType> workTaskTypes = roleSetMap.getOrDefault(asset, new HashSet<>());
            for (int t = 0; t < factoryList.size(); t++) { // t = task
                WorkProjectSeriesFactory workProjectSeriesFactory = factoryList.get(t);
                WorkTaskType workTaskType = workProjectSeriesFactory.getWorkProjectSeriesSchema().getWorkTaskType();
                if (workTaskTypes.contains(workTaskType)) {
                    responseMap.put(t + "_" + wr, 1);
                }
            }

        }
        return responseMap;
    }

    public Map<String, Integer> getWorkerSuitabilityMap() {
        return getStringIntegerMap(partyToWorkTaskTypeListMap, partyList, factoryList);
    }


    public Map<String, Integer> getWorkerDailyCapacityMap() {
        Map<String, Integer> responseMap = new HashMap<>();
        if (dayIndexList == null) {
            initDayTimetableMap();
        }
        for (int i = 0; i < partyList.size(); i++) {
            Party party = partyList.get(i);
            List<ProviderRoleAvailability> providerRoleAvailabilities = partyToAvailabilityListMap.get(party);
            Map<Integer, List<ProviderRoleAvailability>> cycleDayToAvailabilityCountMap = providerRoleAvailabilities.stream().collect(Collectors.groupingBy(avail -> avail.getCycleSubspan().getZeroIndexedCycleDay()));
            for (int j = 0; j < dayIndexList.size(); j++) {
                String workerDayKey = i + "_" + j;
                Integer availabilityConstraint = Optional.ofNullable(cycleDayToAvailabilityCountMap.get(dayIndexList.get(j))).map(List::size).orElse(0);
                responseMap.put(workerDayKey, availabilityConstraint);
            }
        }
        return responseMap;
    }

    public Map<String, Integer> getRoomDailyCapacity() {
        Map<String, Integer> responseMap = new HashMap<>();
        if (dayToCycleSubspanListMap == null) {
            initDayTimetableMap();
        }
        for (int r = 0; r < assetList.size(); r++) { // r for room
            for (int d = 0; d < dayIndexList.size(); d++) { // d for day
                String assetDayKey = r + "_" + d;
                Integer availabilityConstraint = dayToCycleSubspanListMap.get(dayIndexList.get(d)).size();
                responseMap.put(assetDayKey, availabilityConstraint);
            }
        }
        return responseMap;
    }

    public Integer getNumDays() {
        if (dayToCycleSubspanListMap == null) {
            initDayTimetableMap();
        }
        return dayIndexList.size();
    }

    public Integer getNumWorkers() {
        if (partyList == null) {
            initRequiredWorkers();
        }
        return partyList.size();

    }

    public Integer getNumRooms() {
        if (assetList == null) {
            initRequiredAssets();
        }
        return assetList.size();
    }

    public NoOverlapDomainBox getBox() {
        return this.noOverlapDomainBox;
    }
}
