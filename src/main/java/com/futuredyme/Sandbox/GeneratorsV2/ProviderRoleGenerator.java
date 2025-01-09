package com.futuredyme.Sandbox.GeneratorsV2;


import com.futuredyme.Dto.Generic.Types.ProviderRoleTypeDto;
import com.futuredyme.Entities.Party.Person.Person;
import com.futuredyme.Entities.Roles.AvailabilityCode;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTypeSuitability;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleAvailability;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.ServiceLayers.Repositories.CycleSubspanRepository;
import com.futuredyme.ServiceLayers.Repositories.ProviderRoleRepository;
import com.futuredyme.ServiceLayers.Repositories.ProviderRoleTypeWorkTypeSuitabilityRepository;
import com.futuredyme.ServiceLayers.V2.Services.Party.Person.PersonService;
import com.futuredyme.ServiceLayers.Repositories.ProviderRoleAvailabilityRepository;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.ProviderRoleTypeService;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeDomainService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.WorkTypeService;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;


@Component
public class ProviderRoleGenerator {
    private final ProviderRoleRepository providerRoleRepository;
    private final ProviderRoleTypeWorkTypeSuitabilityRepository providerRoleTypeWorkTypeSuitabilityRepository;

    private final ProviderRoleAvailabilityRepository providerRoleAvailabilityRepository;
    private final ProviderRoleTypeService providerRoleTypeService;

    private final KnowledgeDomainService knowledgeDomainService;

    private final CycleSubspanRepository cycleSubspanRepository;
    private final WorkTypeService workTypeService;

    private final PersonGenerator personGenerator;

    public ProviderRoleGenerator(ProviderRoleRepository providerRoleRepository, ProviderRoleTypeWorkTypeSuitabilityRepository providerRoleTypeWorkTypeSuitabilityRepository, ProviderRoleAvailabilityRepository providerRoleAvailabilityRepository, ProviderRoleTypeService providerRoleTypeService, PersonService personService, KnowledgeDomainService knowledgeDomainService, CycleSubspanRepository cycleSubspanRepository, WorkTypeService workTypeService, PersonGenerator personGenerator) {
        this.providerRoleRepository = providerRoleRepository;
        this.providerRoleTypeWorkTypeSuitabilityRepository = providerRoleTypeWorkTypeSuitabilityRepository;
        this.providerRoleAvailabilityRepository = providerRoleAvailabilityRepository;
        this.providerRoleTypeService = providerRoleTypeService;
        this.knowledgeDomainService = knowledgeDomainService;
        this.cycleSubspanRepository = cycleSubspanRepository;
        this.workTypeService = workTypeService;
        this.personGenerator = personGenerator;
    }

    public List<ProviderRole> generateRoles(Integer howMany, Long knowledgeDomainId, String providerRoleTypeName) {
        
        // Retrieve existing data context
        KnowledgeDomain knowledgeDomain = knowledgeDomainService.getEntityById(knowledgeDomainId);
        ProviderRoleType namedRoleType = providerRoleTypeService.getOrCreateEntity(new ProviderRoleTypeDto(null, providerRoleTypeName));
        Function<Person, ProviderRole> roleFromPerson = getRoleFromPersonFunction(knowledgeDomain, namedRoleType);
        RoleSuitabilityGenerator<Person, ProviderRole, ProviderRoleTypeWorkTypeSuitability> roleSuitabilityGenerator = getRoleGenerator(namedRoleType, roleFromPerson);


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
    private RoleSuitabilityGenerator<Person, ProviderRole, ProviderRoleTypeWorkTypeSuitability> getRoleGenerator(ProviderRoleType namedRoleType, Function<Person, ProviderRole> roleFromPerson) {
        CurriedNamedRoleType<Person, ProviderRoleTypeWorkTypeSuitability> roleTypeSuitabilityFunction = getCurriedRoleTypeSuitabilityFunction(namedRoleType);

        // Create availabilities consumer
        Consumer<List<ProviderRole>> postCreationConsumer = getPostCreationConsumer();

        return new RoleSuitabilityGenerator<>(
                providerRoleRepository,
                providerRoleTypeWorkTypeSuitabilityRepository,
                this::convertToPerson,
                roleTypeSuitabilityFunction,
                roleFromPerson,
                postCreationConsumer,
                knowledgeDomainService,
                workTypeService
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
    private Function<WorkType, ProviderRoleTypeWorkTypeSuitability> getSuitabilityFunction(Person person, ProviderRoleType namedRoleType) {
        return (workTaskType -> {
            ProviderRoleTypeWorkTypeSuitability suitability = new ProviderRoleTypeWorkTypeSuitability(
                    person, // base entity - same on each loop
                    namedRoleType, // reference 1 - same on each loop
                    workTaskType // reference 2
            );
            suitability.setRating(4F);
            return suitability;
        });
    }

    private CurriedNamedRoleType<Person, ProviderRoleTypeWorkTypeSuitability> getCurriedRoleTypeSuitabilityFunction(ProviderRoleType namedRoleType) {
        return (Person person) -> getSuitabilityFunction(person, namedRoleType);
    }
    


}
