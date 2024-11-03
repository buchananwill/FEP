package com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider;

import com.futuredyme.Dto.AvailabilitySummaryDto;
import com.futuredyme.Dto.RolePostRequest;
import com.futuredyme.Dto.SuitabilitySummaryDto;
import com.futuredyme.Entities.Interfaces.HasName;
import com.futuredyme.Entities.Interfaces.RatingEntity;
import com.futuredyme.Entities.Roles.AvailabilityCode;
import com.futuredyme.Entities.Roles.Party.Provider.RoleAvailability;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.EntityViews.WorkSchemaNode.WorkTaskTypeViewId;
import com.futuredyme.EntityViews.time.CycleSubspanView;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.V2.Services.Time.CycleSubspanService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.WorkTaskTypeService;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;


public abstract class RolePostRequestHandler<
        BaseEntityDto extends HasName,
        BaseEntity extends HasName,
        RoleEntity,
        Suitability extends RatingEntity,
        Availability extends RoleAvailability<RoleEntity>, RoleDto,
        RoleType
        > {

    protected abstract RoleDto toDto(RoleEntity entity);

    @Transactional
    public List<RoleDto> handleSinglePostRequest(RolePostRequest<BaseEntityDto> request) {
        BaseEntity baseEntity = baseEntityDtoPersister().apply(request.getBaseEntity());
        getStringToRoleTypeMap(request);

        List<Suitability> suitabilities = new ArrayList<>(); //createSuitabilities(request.getSuitabilities(), baseEntity, viewId -> workTaskTypeService().getWorkTaskType(viewId));
        getSuitabilityRepository().saveAllAndFlush(suitabilities);

        BiFunction<BaseEntity, String, RoleEntity> roleEntityBiFunction = roleEntityFromBaseAndTypeName();
        Map<RoleEntity, List<Availability>> availabilities = new HashMap<>(); //createAvailabilities(request.getAvailabilities(), baseEntity, roleEntityBiFunction, this::getCycleSubspans);
        getAvailabilityRepository().saveAllAndFlush(availabilities.values().stream().flatMap(Collection::stream).toList());

        return availabilities.keySet().stream().map(this::toDto).toList();
    }

    protected abstract Map<String, RoleType> getStringToRoleTypeMap(RolePostRequest<BaseEntityDto> request);

    protected abstract Function<BaseEntityDto, BaseEntity> baseEntityDtoPersister();

    private List<Suitability> createSuitabilities(List<SuitabilitySummaryDto> suitabilities, BaseEntity baseEntity, Function<SuitabilitySummaryDto, WorkTaskType> viewIdToWttFunction) {
        List<Suitability> suitabilityList = new ArrayList<>();
        for (SuitabilitySummaryDto suitability : suitabilities) {
            WorkTaskType workTaskType = viewIdToWttFunction.apply(suitability);
            Suitability suitabilityEntity = suitabilityPipelineWithoutSave(baseEntity, suitability.roleTypeName(), workTaskType);
            suitabilityEntity.setRating(suitability.rating());
            suitabilityList.add(suitabilityEntity);
        }
        return suitabilityList;
    }

    protected abstract WorkTaskTypeService workTaskTypeService();

    private Map<RoleEntity, List<Availability>> createAvailabilities(List<AvailabilitySummaryDto> availabilities, BaseEntity baseEntity, BiFunction<BaseEntity, String, RoleEntity> roleEntityFunction, Function<AvailabilitySummaryDto, List<CycleSubspan>> cycleSubspanGetter) {

        Map<RoleEntity, List<Availability>> responseMap = new HashMap<>();
        for (AvailabilitySummaryDto availability : availabilities) {
            List<CycleSubspan> cycleSubspans = cycleSubspanGetter.apply(availability);
            RoleEntity roleEntity = roleEntityFunction.apply(baseEntity, availability.roleTypeName());
            List<Availability> availabilityList = responseMap.computeIfAbsent(roleEntity, k -> new ArrayList<>());
            cycleSubspans.stream().map(cs -> createWithoutSave(roleEntity, cs, availability.availabilityCode()))
                    .forEach(availabilityList::add);
        }
        postAvailabilityCreation(responseMap.values().stream().flatMap(Collection::stream).toList());

        return responseMap;
    }

    private List<CycleSubspan> getCycleSubspans(AvailabilitySummaryDto availabilityPostRequest) {
        return cycleSubspanService().getCycleSubspansWithinRange(availabilityPostRequest.day(), availabilityPostRequest.startTime(), availabilityPostRequest.endTime());
    }

    @Transactional
    public List<RoleDto> handleBatchPostRequest(List<RolePostRequest<BaseEntityDto>> requests) {
        Map<BaseEntityDto, BaseEntity> baseEntityDtoBaseEntityMap = getBaseEntityDtoBaseEntityMap(requests);

        Map<String, RoleType> stringToRoleTypeMap = getStringToRoleTypeMap(requests);

        WorkTaskTypeService workTaskTypeService = workTaskTypeService();


        Set<WorkTaskTypeViewId> workTaskTypeViewIdSet = requests.stream().map(RolePostRequest::getRoleDataMap)
                .map(Map::values)
                .flatMap(Collection::stream)
                .map(RolePostRequest.RoleData::suitabilities)
                .flatMap(Collection::stream)
                .map(workTaskTypeService::getWorkTaskTypeViewId)
                .collect(Collectors.toSet());
        Map<WorkTaskTypeViewId, WorkTaskType> viewIdToWorkTaskTypeMap = workTaskTypeService.getOrCreateFromViewId(workTaskTypeViewIdSet);

        List<Suitability> suitabilities = requests.stream().map(request -> {
                    BaseEntity baseEntity = baseEntityDtoBaseEntityMap.get(request.getBaseEntity());
                    return request.getRoleDataMap().values().stream()
                            .map(RolePostRequest.RoleData::suitabilities)
                            .flatMap(Collection::stream)
                            .map(dto -> {
                                Suitability suitability = this.createSuitability(baseEntity, stringToRoleTypeMap.get(dto.roleTypeName()), viewIdToWorkTaskTypeMap.get(workTaskTypeService.getWorkTaskTypeViewId(dto)));
                                suitability.setRating(dto.rating());
                                return suitability;
                            })
                            .toList();

                })
                .flatMap(Collection::stream)
                .toList();
        getSuitabilityRepository().saveAllAndFlush(suitabilities);

        Map<Long, CycleSubspan> longCycleSubspanMap = MappingFunctions.mapIdsToEntities(cycleSubspanService().getEntityList());
        Map<Long, CycleSubspanView> longCycleSubspanViewMap = MappingFunctions.mapIdsToEntities(cycleSubspanService().getCycleSubspanViews());
        Map<CycleSubspanView, CycleSubspan> viewToCycleSubspanMap = MappingFunctions.joinMapsOnCommonKey(longCycleSubspanViewMap, longCycleSubspanMap);
        Function<AvailabilitySummaryDto, List<CycleSubspan>> cycleSubspanFunction = dto ->
                viewToCycleSubspanMap.entrySet().stream()
                        .filter(entry -> {
                            CycleSubspanView key = entry.getKey();
                            return key.getStartTime().isAfter(dto.startTime()) && key.getEndTime().isBefore(dto.endTime()) && dto.day().equals(key.getDayOfWeek());
                        }).map(Map.Entry::getValue)
                        .toList();


        Map<BaseEntity, Map<String, RoleEntity>> baseEntityToStringToRoleEntityMap = getBaseEntityToStringToRoleEntityMap(baseEntityDtoBaseEntityMap, requests, stringToRoleTypeMap);


        List<Map<RoleEntity, List<Availability>>> list = requests.stream().map(request ->
                createAvailabilities(
                        request.getRoleDataMap().values().stream().map(RolePostRequest.RoleData::availabilities).flatMap(Collection::stream).toList(),
                        baseEntityDtoBaseEntityMap.get(request.getBaseEntity()),
                        (baseEntity, roleTypeName) -> baseEntityToStringToRoleEntityMap.get(baseEntity).get(roleTypeName),
                        cycleSubspanFunction
                )).toList();
        List<Availability> availabilities = list.stream().map(Map::values).flatMap(Collection::stream)
                .flatMap(Collection::stream)
                .toList();
        getAvailabilityRepository().saveAllAndFlush(availabilities);
        return list.stream().map(Map::keySet)
                .flatMap(Collection::stream)
                .map(this::toDto).toList();

    }

    protected abstract Suitability createSuitability(BaseEntity baseEntity, RoleType roleType, WorkTaskType workTaskType);

    protected abstract Map<String, RoleType> getStringToRoleTypeMap(List<RolePostRequest<BaseEntityDto>> requests);

    private @NotNull Map<BaseEntityDto, BaseEntity> getBaseEntityDtoBaseEntityMap(List<RolePostRequest<BaseEntityDto>> requests) {
        List<BaseEntityDto> baseEntityDtos = requests.stream().map(RolePostRequest::getBaseEntity).toList();
        Map<String, BaseEntityDto> baseEntityDtoMap = MappingFunctions.getNameToEntityMap(baseEntityDtos);
        List<BaseEntity> baseEntities = baseEntityDtoListPersister().apply(baseEntityDtos);
        Map<String, BaseEntity> nameToEntityMap = MappingFunctions.getNameToEntityMap(baseEntities);
        Map<BaseEntityDto, BaseEntity> baseEntityDtoBaseEntityMap = MappingFunctions.joinMapsOnCommonKey(baseEntityDtoMap, nameToEntityMap);
        return baseEntityDtoBaseEntityMap;
    }

    protected abstract Map<BaseEntity, Map<String, RoleEntity>> getBaseEntityToStringToRoleEntityMap(Map<BaseEntityDto, BaseEntity> baseEntityDtoBaseEntityMap, List<RolePostRequest<BaseEntityDto>> requests, Map<String, RoleType> stringToRoleTypeMap);

    protected abstract Suitability suitabilityPipelineWithoutSave(BaseEntity baseEntity, String roleTypeName, WorkTaskType workTaskType);

    protected abstract JpaRepository<Suitability, ?> getSuitabilityRepository();

    protected abstract Function<List<BaseEntityDto>, List<BaseEntity>> baseEntityDtoListPersister();

    protected abstract BiFunction<BaseEntity, String, RoleEntity> roleEntityFromBaseAndTypeName();

    protected abstract Availability createWithoutSave(RoleEntity roleEntity, CycleSubspan cycleSubspan, AvailabilityCode availabilityCode);

    protected abstract JpaRepository<Availability, ?> getAvailabilityRepository();

    protected abstract CycleSubspanService cycleSubspanService();

    protected void postAvailabilityCreation(List<Availability> availabilities) {

    }


}
