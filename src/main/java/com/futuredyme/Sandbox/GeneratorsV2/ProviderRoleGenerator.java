package com.futuredyme.Sandbox.GeneratorsV2;


import com.futuredyme.Dto.Generic.Primary.PersonDto;
import com.futuredyme.Dto.Generic.Types.ProviderRoleTypeDto;
import com.futuredyme.Entities.Party.Person.Person;
import com.futuredyme.Entities.Roles.AvailabilityCode;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleAvailability;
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
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

import static com.futuredyme.ServiceLayers.Utils.MappingFunctions.TRANSIENT_ID_OFFSET;


@Component
public class ProviderRoleGenerator {
    private final ProviderRoleRepository providerRoleRepository;
    private final ProviderRoleTypeWorkTaskTypeSuitabilityRepository providerRoleTypeWorkTaskTypeSuitabilityRepository;

    private final ProviderRoleAvailabilityRepository providerRoleAvailabilityRepository;
    private final ProviderRoleTypeService providerRoleTypeService;

    private final KnowledgeDomainService knowledgeDomainService;

    private final CycleSubspanRepository cycleSubspanRepository;
    private final WorkTaskTypeService workTaskTypeService;

    private final PersonGenerator personGenerator;

    public ProviderRoleGenerator(ProviderRoleRepository providerRoleRepository, ProviderRoleTypeWorkTaskTypeSuitabilityRepository providerRoleTypeWorkTaskTypeSuitabilityRepository, ProviderRoleAvailabilityRepository providerRoleAvailabilityRepository, ProviderRoleTypeService providerRoleTypeService, PersonService personService, KnowledgeDomainService knowledgeDomainService, CycleSubspanRepository cycleSubspanRepository, WorkTaskTypeService workTaskTypeService, PersonGenerator personGenerator) {
        this.providerRoleRepository = providerRoleRepository;
        this.providerRoleTypeWorkTaskTypeSuitabilityRepository = providerRoleTypeWorkTaskTypeSuitabilityRepository;
        this.providerRoleAvailabilityRepository = providerRoleAvailabilityRepository;
        this.providerRoleTypeService = providerRoleTypeService;
        this.knowledgeDomainService = knowledgeDomainService;
        this.cycleSubspanRepository = cycleSubspanRepository;
        this.workTaskTypeService = workTaskTypeService;
        this.personGenerator = personGenerator;
    }

    public List<ProviderRole> generateRoles(Integer howMany, Long knowledgeDomainId, String providerRoleTypeName) {
        
        // Retrieve existing data context
        KnowledgeDomain knowledgeDomain = knowledgeDomainService.getEntityById(knowledgeDomainId);
        ProviderRoleType namedRoleType = providerRoleTypeService.getOrCreateEntity(new ProviderRoleTypeDto(providerRoleTypeName, null));
        Function<Person, ProviderRole> roleFromPerson = getRoleFromPersonFunction(knowledgeDomain, namedRoleType);
        RoleSuitabilityGenerator<Person, ProviderRole, ProviderRoleTypeWorkTaskTypeSuitability> roleSuitabilityGenerator = getRoleGenerator(namedRoleType, roleFromPerson);


        return roleSuitabilityGenerator.generateRoles(howMany, knowledgeDomainId);
    }

    @NotNull
    private static Function<Person, ProviderRole> getRoleFromPersonFunction(KnowledgeDomain knowledgeDomain, ProviderRoleType namedRoleType) {
        return (person) -> {
            ProviderRole providerRole = new ProviderRole(knowledgeDomain, person);
            providerRole.setType(namedRoleType);
            return providerRole;
        };
    }

    @NotNull
    private RoleSuitabilityGenerator<Person, ProviderRole, ProviderRoleTypeWorkTaskTypeSuitability> getRoleGenerator(ProviderRoleType namedRoleType, Function<Person, ProviderRole> roleFromPerson) {
        CurriedNamedRoleType<Person, ProviderRoleTypeWorkTaskTypeSuitability> roleTypeSuitabilityFunction = getCurriedRoleTypeSuitabilityFunction(namedRoleType);

        // Create availabilities consumer
        Consumer<List<ProviderRole>> postCreationConsumer = getPostCreationConsumer();

        return new RoleSuitabilityGenerator<>(
                providerRoleRepository,
                providerRoleTypeWorkTaskTypeSuitabilityRepository,
                this::convertToPerson,
                roleTypeSuitabilityFunction,
                roleFromPerson,
                postCreationConsumer,
                knowledgeDomainService,
                workTaskTypeService
        );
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
        providerRoleAvailabilityRepository.saveAll(availabilityList);
        };
    }

    private Person convertToPerson(int i) {
        return personGenerator.get();
    }

    @NotNull
    private Function<WorkTaskType, ProviderRoleTypeWorkTaskTypeSuitability> getSuitabilityFunction(Person person, ProviderRoleType namedRoleType) {
        return (workTaskType -> {
            ProviderRoleTypeWorkTaskTypeSuitability suitability = new ProviderRoleTypeWorkTaskTypeSuitability(
                    person, // base entity - same on each loop
                    namedRoleType, // reference 1 - same on each loop
                    workTaskType // reference 2
            );
            suitability.setRating(4F);
            return suitability;
        });
    }

    private CurriedNamedRoleType<Person, ProviderRoleTypeWorkTaskTypeSuitability> getCurriedRoleTypeSuitabilityFunction(ProviderRoleType namedRoleType) {
        return (Person person) -> getSuitabilityFunction(person, namedRoleType);
    }
    


}
