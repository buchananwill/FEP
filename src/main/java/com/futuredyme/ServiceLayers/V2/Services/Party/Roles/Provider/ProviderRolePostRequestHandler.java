package com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider;

import com.futuredyme.Dto.Generic.Primary.PersonDto;
import com.futuredyme.Dto.Generic.Tertiary.ProviderRoleDto;
import com.futuredyme.Dto.Generic.Types.ProviderRoleTypeDto;
import com.futuredyme.Entities.Party.Person.Person;
import com.futuredyme.Entities.Roles.AvailabilityCode;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleAvailability;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleTypeWorkTaskTypeSuitability;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.ServiceLayers.Repositories.ProviderRoleAvailabilityRepository;
import com.futuredyme.ServiceLayers.Repositories.ProviderRoleTypeWorkTaskTypeSuitabilityRepository;
import com.futuredyme.ServiceLayers.V2.Services.Party.Person.PersonService;
import com.futuredyme.ServiceLayers.V2.Services.Time.CycleSubspanService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.WorkTaskTypeService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

import java.util.function.BiFunction;
import java.util.function.Function;

@Service
public class ProviderRolePostRequestHandler extends RolePostRequestHandler<PersonDto, Person, ProviderRole, ProviderRoleTypeWorkTaskTypeSuitability, ProviderRoleAvailability> {

    private final PersonService personService;
    private final WorkTaskTypeService workTaskTypeService;
    private final ProviderRoleTypeWorkTaskTypeSuitabilityRepository providerRoleTypeWorkTaskTypeSuitabilityRepository;
    private final ProviderRoleTypeService providerRoleTypeService;
    private final ProviderRoleService providerRoleService;
    private final ProviderRoleAvailabilityRepository providerRoleAvailabilityRepository;
    private final CycleSubspanService cycleSubspanService;


    @Override
    protected CycleSubspanService cycleSubspanService() {
        return cycleSubspanService;
    }

    public ProviderRolePostRequestHandler(PersonService personService, WorkTaskTypeService workTaskTypeService, ProviderRoleTypeWorkTaskTypeSuitabilityRepository providerRoleTypeWorkTaskTypeSuitabilityRepository, ProviderRoleTypeService providerRoleTypeService, ProviderRoleService providerRoleService,
                                          ProviderRoleAvailabilityRepository providerRoleAvailabilityRepository, CycleSubspanService cycleSubspanService) {
        this.personService = personService;
        this.workTaskTypeService = workTaskTypeService;
        this.providerRoleTypeWorkTaskTypeSuitabilityRepository = providerRoleTypeWorkTaskTypeSuitabilityRepository;
        this.providerRoleTypeService = providerRoleTypeService;
        this.providerRoleService = providerRoleService;
        this.providerRoleAvailabilityRepository = providerRoleAvailabilityRepository;
        this.cycleSubspanService = cycleSubspanService;
    }

    @Override
    protected Function<PersonDto, Person> baseEntityDtoPersister() {
        return personService::getOrCreateEntity;
    }


    @Override
    protected ProviderRoleTypeWorkTaskTypeSuitability suitabilityPipelineWithoutSave(Person person, String providerRoleTypeName, WorkTaskType workTaskType) {
        ProviderRoleType orCreateEntity = providerRoleTypeService.getOrCreateEntity(new ProviderRoleTypeDto(providerRoleTypeName, null));
        return new ProviderRoleTypeWorkTaskTypeSuitability(person, orCreateEntity, workTaskType);
    }

    @Override
    protected WorkTaskTypeService workTaskTypeService() {
        return workTaskTypeService;
    }

    @Override
    protected BiFunction<Person, String, ProviderRole> roleEntityBiFunction() {
        return (person, str) -> providerRoleService.getOrCreateEntity(new ProviderRoleDto(
                null,
                null,
                null,
                person.getId(),
                null,
                null,
                new ProviderRoleTypeDto(str, null)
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
