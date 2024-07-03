package com.futuredyme.Sandbox.GeneratorsV2;

import com.futuredyme.Dto.Bespoke.InitRequests.BulkRepeatPostRequest;
import com.futuredyme.Dto.Bespoke.InitRequests.ProviderRolePostRequest;
import com.futuredyme.Dto.Generic.Tertiary.ProviderRoleDto;
import com.futuredyme.Entities.Party.Person.Person;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.ServiceLayers.Repositories.ProviderRoleTypeWorkTaskTypeSuitabilityRepository;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.ProviderRoleService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.ProviderRoleTypeService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.Suitability.ProviderRoleSuitabilityService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.WorkTaskTypeService;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.function.Function;

@Component
public class ProviderRoleBulkRequestProcessor {

    private final WorkTaskTypeService workTaskTypeService;

    private final PersonGenerator personGenerator;

    private final ProviderRoleTypeService providerRoleTypeService;

    private final ProviderRoleTypeWorkTaskTypeSuitabilityRepository providerRoleTypeWorkTaskTypeSuitabilityRepository;

    private final ProviderRoleService providerRoleService;

    private final BulkPostRequestProcessor<ProviderRolePostRequest, List<ProviderRole>> postRequestProcessor = new BulkPostRequestProcessor<>(this::handleRequest);

    public ProviderRoleBulkRequestProcessor(WorkTaskTypeService workTaskTypeService, PersonGenerator personGenerator, ProviderRoleTypeService providerRoleTypeService, ProviderRoleSuitabilityService providerRoleSuitabilityService, ProviderRoleTypeWorkTaskTypeSuitabilityRepository providerRoleTypeWorkTaskTypeSuitabilityRepository, ProviderRoleService providerRoleService) {
        this.workTaskTypeService = workTaskTypeService;
        this.personGenerator = personGenerator;
        this.providerRoleTypeService = providerRoleTypeService;
        this.providerRoleTypeWorkTaskTypeSuitabilityRepository = providerRoleTypeWorkTaskTypeSuitabilityRepository;
        this.providerRoleService = providerRoleService;
    }

    public List<ProviderRole> handleBulkRequest(BulkRepeatPostRequest<ProviderRolePostRequest> bulkPostRequest) {
        return postRequestProcessor.processBulkRequest(bulkPostRequest).stream()
                .flatMap(List::stream)
                .distinct().toList();
    }

    private List<ProviderRole> handleRequest(List<ProviderRolePostRequest> providerRolePostRequests) {
        Person person = personGenerator.get();
        Function<ProviderRolePostRequest, ProviderRole> providerRoleFactory = getProviderRoleFactory(person);
        return providerRolePostRequests.stream()
                .map(providerRoleFactory)
                .toList();

    }

    private Function<ProviderRolePostRequest, ProviderRole> getProviderRoleFactory(Person person) {
        return (providerRolePostRequest -> {
            ProviderRoleType providerRoleType = providerRoleTypeService.getOrCreateEntity(providerRolePostRequest.providerRoleTypeExample());
            ProviderRoleDto providerRoleDto = new ProviderRoleDto(
                    providerRoleType.getName() + person.getId(),
                    null,
                    null,
                    person.getId(),
                    null,
                    null,
                    providerRoleType.convertToDto()
            );
            ProviderRole providerRole = providerRoleService.getOrCreateEntity(providerRoleDto);
            List<WorkTaskType> entitiesFromDtoExampleList = workTaskTypeService.getEntitiesFromDtoExampleList(providerRolePostRequest.workTaskTypeExampleList());
            Function<WorkTaskType, ProviderRoleTypeWorkTaskTypeSuitability> suitabilityMapper = (wtt) -> new ProviderRoleTypeWorkTaskTypeSuitability(person, providerRoleType, wtt);
            List<ProviderRoleTypeWorkTaskTypeSuitability> list = entitiesFromDtoExampleList.stream()
                    .map(suitabilityMapper)
                    .toList();
            providerRoleTypeWorkTaskTypeSuitabilityRepository.saveAllAndFlush(list);
            return providerRole;
        });
    }
}
