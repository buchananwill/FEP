package com.futuredyme.Sandbox.GeneratorsV2;

import com.futuredyme.Dto.Bespoke.InitRequests.BulkRepeatPostRequest;
import com.futuredyme.Dto.Bespoke.InitRequests.ProviderRolePostRequest;
import com.futuredyme.Dto.Generic.Tertiary.ProviderRoleDto;
import com.futuredyme.Entities.Party.Person.Person;
import com.futuredyme.Entities.Roles.AvailabilityCode;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleAvailability;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.ServiceLayers.Repositories.CycleSubspanRepository;
import com.futuredyme.ServiceLayers.Repositories.ProviderRoleTypeWorkTaskTypeSuitabilityRepository;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.ProviderRoleAvailabilityRepository;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.ProviderRoleService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.ProviderRoleTypeService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.Suitability.ProviderRoleSuitabilityService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.WorkTaskTypeService;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

@Component
public class ProviderRoleBulkRequestProcessor {

    private final WorkTaskTypeService workTaskTypeService;

    private final PersonGenerator personGenerator;

    private final ProviderRoleTypeService providerRoleTypeService;

    private final ProviderRoleTypeWorkTaskTypeSuitabilityRepository providerRoleTypeWorkTaskTypeSuitabilityRepository;

    private final ProviderRoleService providerRoleService;

    private final CycleSubspanRepository cycleSubspanRepository;

    private final ProviderRoleAvailabilityRepository providerRoleAvailabilityRepository;

    private final BulkPostRequestProcessor<ProviderRolePostRequest, List<ProviderRole>> postRequestProcessor = new BulkPostRequestProcessor<>(this::handleRequest);



    public ProviderRoleBulkRequestProcessor(WorkTaskTypeService workTaskTypeService, PersonGenerator personGenerator, ProviderRoleTypeService providerRoleTypeService, ProviderRoleSuitabilityService providerRoleSuitabilityService, ProviderRoleTypeWorkTaskTypeSuitabilityRepository providerRoleTypeWorkTaskTypeSuitabilityRepository, ProviderRoleService providerRoleService, CycleSubspanRepository cycleSubspanRepository, ProviderRoleAvailabilityRepository providerRoleAvailabilityRepository) {
        this.workTaskTypeService = workTaskTypeService;
        this.personGenerator = personGenerator;
        this.providerRoleTypeService = providerRoleTypeService;
        this.providerRoleTypeWorkTaskTypeSuitabilityRepository = providerRoleTypeWorkTaskTypeSuitabilityRepository;
        this.providerRoleService = providerRoleService;
        this.cycleSubspanRepository = cycleSubspanRepository;
        this.providerRoleAvailabilityRepository = providerRoleAvailabilityRepository;
    }

    @Transactional
    public List<ProviderRole> handleBulkRequest(BulkRepeatPostRequest<ProviderRolePostRequest> bulkPostRequest) {
        Consumer<List<ProviderRole>> postCreationConsumer = getPostCreationConsumer();
        List<ProviderRole> list = postRequestProcessor.processBulkRequest(bulkPostRequest).stream()
                .flatMap(List::stream)
                .distinct().toList();
        postCreationConsumer.accept(list);
        return list;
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
            Function<WorkTaskType, ProviderRoleTypeWorkTaskTypeSuitability> suitabilityMapper = (wtt) -> {
                ProviderRoleTypeWorkTaskTypeSuitability providerRoleTypeWorkTaskTypeSuitability = new ProviderRoleTypeWorkTaskTypeSuitability(person, providerRoleType, wtt);
                providerRoleTypeWorkTaskTypeSuitability.setRating(4F);
                return providerRoleTypeWorkTaskTypeSuitability;
            };
            List<ProviderRoleTypeWorkTaskTypeSuitability> list = entitiesFromDtoExampleList.stream()
                    .map(suitabilityMapper)
                    .toList();
            providerRoleTypeWorkTaskTypeSuitabilityRepository.saveAllAndFlush(list);
            return providerRole;
        });


    }

    @NotNull
    private Consumer<List<ProviderRole>> getPostCreationConsumer() {
        List<CycleSubspan> allCycleSubspans = cycleSubspanRepository.findAll();
        return (providerRolesSaved) -> {
            List<ProviderRoleAvailability> availabilityList = new ArrayList<>();
            for (CycleSubspan cycleSubspan : allCycleSubspans) {
                for (ProviderRole providerRole : providerRolesSaved) {
                    availabilityList.add(new ProviderRoleAvailability(providerRole, cycleSubspan, AvailabilityCode.TRUE));
                }
            }
            providerRoleAvailabilityRepository.saveAllAndFlush(availabilityList);
        };
    }
}
