package com.futuredyme.Sandbox.GeneratorsV2;


import com.futuredyme.Dto.Generic.Primary.PersonDto;
import com.futuredyme.Dto.Generic.Types.ProviderRoleTypeDto;
import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import com.futuredyme.Entities.Party.Person.Person;
import com.futuredyme.Entities.Roles.AvailabilityCode;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Roles.Party.ProviderRoleAvailability;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Sandbox.RandomNameGenerator;
import com.futuredyme.ServiceLayers.Repositories.CycleSubspanRepository;
import com.futuredyme.ServiceLayers.Repositories.ProviderRoleRepository;
import com.futuredyme.ServiceLayers.Repositories.ProviderRoleTypeWorkTaskTypeSuitabilityRepository;
import com.futuredyme.ServiceLayers.V2.Services.Party.Person.PersonService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.ProviderRoleAvailabilityRepository;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.ProviderRoleTypeService;
import com.futuredyme.ServiceLayers.V2.Services.ServiceCategory.KnowledgeDomainService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.WorkTaskTypeService;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static com.futuredyme.Sandbox.CoreTypes.PartyAndRoleTypes.TEACHER_PROVIDER_ROLE_TYPE_NAME;
import static com.futuredyme.ServiceLayers.Utils.MappingFunctions.TRANSIENT_ID_OFFSET;


@Component
public class ProviderRoleGenerator {
    private static final String TEACHER = TEACHER_PROVIDER_ROLE_TYPE_NAME;
    private final ProviderRoleRepository providerRoleRepository;
    private final ProviderRoleTypeWorkTaskTypeSuitabilityRepository providerRoleTypeWorkTaskTypeSuitabilityRepository;

    private final ProviderRoleAvailabilityRepository providerRoleAvailabilityRepository;
    private final ProviderRoleTypeService providerRoleTypeService;
    private final PersonService personService;
    private final KnowledgeDomainService knowledgeDomainService;

    private final CycleSubspanRepository cycleSubspanRepository;
    private final WorkTaskTypeService workTaskTypeService;

    public ProviderRoleGenerator(ProviderRoleRepository providerRoleRepository, ProviderRoleTypeWorkTaskTypeSuitabilityRepository providerRoleTypeWorkTaskTypeSuitabilityRepository, ProviderRoleAvailabilityRepository providerRoleAvailabilityRepository, ProviderRoleTypeService providerRoleTypeService, PersonService personService, KnowledgeDomainService knowledgeDomainService, CycleSubspanRepository cycleSubspanRepository, WorkTaskTypeService workTaskTypeService) {
        this.providerRoleRepository = providerRoleRepository;
        this.providerRoleTypeWorkTaskTypeSuitabilityRepository = providerRoleTypeWorkTaskTypeSuitabilityRepository;
        this.providerRoleAvailabilityRepository = providerRoleAvailabilityRepository;
        this.providerRoleTypeService = providerRoleTypeService;
        this.personService = personService;
        this.knowledgeDomainService = knowledgeDomainService;
        this.cycleSubspanRepository = cycleSubspanRepository;
        this.workTaskTypeService = workTaskTypeService;
    }

    public List<ProviderRole> generateRoles(Integer howMany, Long knowledgeDomainId, String providerRoleTypeName) {
        // Retrieve existing data context
        KnowledgeDomain knowledgeDomain = knowledgeDomainService.getEntityById(knowledgeDomainId);
        List<WorkTaskType> entitiesFromDtoExampleList = workTaskTypeService.getEntitiesFromDtoExampleList(List.of(new WorkTaskTypeDto(
                null,
                null,
                null,
                null,
                knowledgeDomainId,
                null,
                null,
                null,
                null,
                null
        )));
        ProviderRoleType namedRoleType = providerRoleTypeService.getOrCreateEntity(new ProviderRoleTypeDto(providerRoleTypeName, null));

        // Set up lists
        List<Person> personList = new ArrayList<>();
        List<ProviderRoleTypeWorkTaskTypeSuitability> suitabilityList = new ArrayList<>();
        List<ProviderRole> providerRoles = new ArrayList<>();

        // Create teachers
        for (int i = 0; i < howMany; i++) {
            PersonDto personDto = new PersonDto(TRANSIENT_ID_OFFSET + i, LocalDate.now(), RandomNameGenerator.getRandomFirstName(), RandomNameGenerator.getRandomLastName());
            Person person = personService.getOrCreateEntity(personDto);
            personList.add(person);
            for (WorkTaskType workTaskType : entitiesFromDtoExampleList) {
                ProviderRoleTypeWorkTaskTypeSuitability providerRoleTypeWorkTaskTypeSuitability = new ProviderRoleTypeWorkTaskTypeSuitability(
                        person,
                        namedRoleType,
                        workTaskType
                );
                suitabilityList.add(providerRoleTypeWorkTaskTypeSuitability);
            }
            ProviderRole providerRole = new ProviderRole(knowledgeDomain, person);
            providerRole.setType(namedRoleType);
            providerRoles.add(providerRole);
        }

        // Save teachers and suitabilities
        providerRoleTypeWorkTaskTypeSuitabilityRepository.saveAll(suitabilityList);
        List<ProviderRole> providerRolesSaved = providerRoleRepository.saveAll(providerRoles);

        // Create availabilities
        List<CycleSubspan> allCycleSubspans = cycleSubspanRepository.findAll();
        List<ProviderRoleAvailability> availabilityList = new ArrayList<>();
        for (CycleSubspan cycleSubspan : allCycleSubspans) {
            for (ProviderRole providerRole : providerRolesSaved) {
                availabilityList.add(new ProviderRoleAvailability(providerRole, cycleSubspan, AvailabilityCode.TRUE));
            }
        }
        providerRoleAvailabilityRepository.saveAllAndFlush(availabilityList);
        return providerRolesSaved;
    }


}
