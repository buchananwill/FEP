package com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider;

import com.futuredyme.Dto.AvailabilitySummaryDto;
import com.futuredyme.Dto.PersonDto;
import com.futuredyme.Dto.Generic.Tertiary.ProviderRoleDto;
import com.futuredyme.Dto.Generic.Types.ProviderRoleTypeDto;
import com.futuredyme.Dto.RolePostRequest;
import com.futuredyme.Entities.Party.Person.Person;
import com.futuredyme.Entities.Roles.AvailabilityCode;
import com.futuredyme.Entities.Roles.Party.Provider.*;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.ServiceLayers.Repositories.PersonRepository;
import com.futuredyme.ServiceLayers.Repositories.ProviderRoleAvailabilityRepository;
import com.futuredyme.ServiceLayers.Repositories.ProviderRoleRepository;
import com.futuredyme.ServiceLayers.Repositories.ProviderRoleTypeWorkTaskTypeSuitabilityRepository;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.V2.Services.Party.Person.PersonService;
import com.futuredyme.ServiceLayers.V2.Services.Time.CycleSubspanService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.WorkTaskTypeService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ProviderRolePostRequestHandler extends RolePostRequestHandler<PersonDto, Person, ProviderRole, ProviderRoleTypeWorkTaskTypeSuitability, ProviderRoleAvailability, ProviderRoleDto, ProviderRoleType> {

    public static final int SECONDS_PER_HOUR = 3600;
    private final PersonService personService;
    private final WorkTaskTypeService workTaskTypeService;
    private final ProviderRoleTypeWorkTaskTypeSuitabilityRepository providerRoleTypeWorkTaskTypeSuitabilityRepository;
    private final ProviderRoleTypeService providerRoleTypeService;
    private final ProviderRoleService providerRoleService;
    private final ProviderRoleAvailabilityRepository providerRoleAvailabilityRepository;
    private final CycleSubspanService cycleSubspanService;
    private final PersonRepository personRepository;
    private final ProviderRoleRepository providerRoleRepository;


    @Override
    protected CycleSubspanService cycleSubspanService() {
        return cycleSubspanService;
    }

    @Override
    protected void postAvailabilityCreation(List<ProviderRoleAvailability> providerRoleAvailabilities) {
        Map<ProviderRole, List<ProviderRoleAvailability>> providerRoleListMap = providerRoleAvailabilities.stream().collect(Collectors.groupingBy(ProviderRoleAvailability::getProviderRole));
        Map<ProviderRole, Optional<Duration>> providerRoleOptionalMap = MappingFunctions.replaceValuesKeepKeys(providerRoleListMap, list -> list.stream().map(ProviderRoleAvailability::getCycleSubspan).map(CycleSubspan::getDuration).reduce(Duration::plus));
        providerRoleOptionalMap.forEach((role, duration) -> role.setMaximumWeeklyHours(duration.map(Duration::getSeconds).map(seconds -> (double) seconds / SECONDS_PER_HOUR).map(Double::floatValue).orElse(0F)));
        super.postAvailabilityCreation(providerRoleAvailabilities);
    }

    public ProviderRolePostRequestHandler(PersonService personService, WorkTaskTypeService workTaskTypeService, ProviderRoleTypeWorkTaskTypeSuitabilityRepository providerRoleTypeWorkTaskTypeSuitabilityRepository, ProviderRoleTypeService providerRoleTypeService, ProviderRoleService providerRoleService,
                                          ProviderRoleAvailabilityRepository providerRoleAvailabilityRepository, CycleSubspanService cycleSubspanService,
                                          PersonRepository personRepository, ProviderRoleRepository providerRoleRepository) {
        this.personService = personService;
        this.workTaskTypeService = workTaskTypeService;
        this.providerRoleTypeWorkTaskTypeSuitabilityRepository = providerRoleTypeWorkTaskTypeSuitabilityRepository;
        this.providerRoleTypeService = providerRoleTypeService;
        this.providerRoleService = providerRoleService;
        this.providerRoleAvailabilityRepository = providerRoleAvailabilityRepository;
        this.cycleSubspanService = cycleSubspanService;
        this.personRepository = personRepository;
        this.providerRoleRepository = providerRoleRepository;
    }

    @Override
    protected ProviderRoleDto toDto(ProviderRole providerRole) {
        return providerRole.convertToDto();
    }

    @Override
    protected Function<PersonDto, Person> baseEntityDtoPersister() {
        return personService::getOrCreateEntity;
    }

    @Override
    protected Function<List<PersonDto>, List<Person>> baseEntityDtoListPersister() {
        return list -> personRepository.saveAllAndFlush(list.stream().map(Person::new).toList());
    }

    @Override
    protected Map<String, ProviderRoleType> getStringToRoleTypeMap(RolePostRequest<PersonDto> request) {
        return getStringToRoleTypeMap(List.of(request));
    }

    @Override
    protected Map<String, ProviderRoleType> getStringToRoleTypeMap(List<RolePostRequest<PersonDto>> rolePostRequests) {
        Set<String> roleTypeNameSet = rolePostRequests.stream().map(RolePostRequest::getRoleDataMap)
                .map(Map::keySet)
                .flatMap(Collection::stream)
                .collect(Collectors.toSet());
        return MappingFunctions.getNameToEntityMap(providerRoleTypeService.findByName(roleTypeNameSet));
    }

    @Override
    protected ProviderRoleTypeWorkTaskTypeSuitability createSuitability(Person person, ProviderRoleType providerRoleType, WorkTaskType workTaskType) {
        return new ProviderRoleTypeWorkTaskTypeSuitability(person, providerRoleType, workTaskType);
    }

    @Override
    protected ProviderRoleTypeWorkTaskTypeSuitability suitabilityPipelineWithoutSave(Person person, String roleTypeName, WorkTaskType workTaskType) {
        ProviderRoleType orCreateEntity = providerRoleTypeService.getOrCreateEntity(new ProviderRoleTypeDto(null, roleTypeName));
        return new ProviderRoleTypeWorkTaskTypeSuitability(person, orCreateEntity, workTaskType);
    }

    @Override
    protected WorkTaskTypeService workTaskTypeService() {
        return workTaskTypeService;
    }

    @Override
    protected Map<Person, Map<String, ProviderRole>> getBaseEntityToStringToRoleEntityMap(Map<PersonDto, Person> personDtoPersonMap, List<RolePostRequest<PersonDto>> rolePostRequests, Map<String, ProviderRoleType> stringToRoleTypeMap) {
        Map<Person, Map<String, ProviderRole>> personMapHashMap = new HashMap<>();

        for (RolePostRequest<PersonDto> rolePostRequest : rolePostRequests) {
            Person person = personDtoPersonMap.get(rolePostRequest.getBaseEntity());
            Map<String, ProviderRole> stringAssetRoleMap = personMapHashMap.computeIfAbsent(person, k -> new HashMap<>());
            List<AvailabilitySummaryDto> availabilitySummaryDtos = rolePostRequest.getRoleDataMap().values().stream()
                    .map(RolePostRequest.RoleData::availabilities)
                    .flatMap(Collection::stream)
                    .toList();
            for (AvailabilitySummaryDto availability : availabilitySummaryDtos) {
                stringAssetRoleMap.computeIfAbsent(availability.roleTypeName(), k -> new ProviderRole(person, stringToRoleTypeMap.get(k)));
            }
        }

        List<ProviderRole> list = personMapHashMap.values().stream().map(Map::values).flatMap(Collection::stream)
                .toList();
        providerRoleRepository.saveAllAndFlush(list);

        return personMapHashMap;
    }

    @Override
    protected BiFunction<Person, String, ProviderRole> roleEntityFromBaseAndTypeName() {
        return (person, str) -> providerRoleService.getOrCreateEntity(new ProviderRoleDto(
                null,
                null,
                null,
                person.getId(),
                null,
                null,
                new ProviderRoleTypeDto(null, str)
        ));
    }

    @Override
    protected ProviderRoleAvailability createWithoutSave(ProviderRole providerRole, CycleSubspan cycleSubspan, AvailabilityCode availabilityCode) {
        return new ProviderRoleAvailability(providerRole, cycleSubspan, availabilityCode);
    }

    @Override
    protected JpaRepository<ProviderRoleTypeWorkTaskTypeSuitability, ?> getSuitabilityRepository() {
        return providerRoleTypeWorkTaskTypeSuitabilityRepository;
    }

    @Override
    protected JpaRepository<ProviderRoleAvailability, ?> getAvailabilityRepository() {
        return providerRoleAvailabilityRepository;
    }


}
