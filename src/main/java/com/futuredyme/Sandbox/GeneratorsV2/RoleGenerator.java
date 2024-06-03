package com.futuredyme.Sandbox.GeneratorsV2;


import com.futuredyme.Dto.Generic.Primary.PersonDto;
import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import com.futuredyme.Entities.Party.Person.Person;
import com.futuredyme.Entities.Roles.AvailabilityCode;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleAvailability;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Sandbox.RandomNameGenerator;
import com.futuredyme.ServiceLayers.Repositories.CycleSubspanRepository;
import com.futuredyme.ServiceLayers.V2.Services.Party.Person.PersonService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.ProviderRoleAvailabilityRepository;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.ProviderRoleTypeService;
import com.futuredyme.ServiceLayers.V2.Services.ServiceCategory.KnowledgeDomainService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.WorkTaskTypeService;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

import static com.futuredyme.Sandbox.CoreTypes.PartyAndRoleTypes.TEACHER_PROVIDER_ROLE_TYPE_NAME;
import static com.futuredyme.ServiceLayers.Utils.MappingFunctions.TRANSIENT_ID_OFFSET;



public class RoleGenerator<BaseEntity, RoleEntity, RoleSuitabilityEntity> {
    private final JpaRepository<RoleEntity, Long> roleRepository;
    private final JpaRepository<RoleSuitabilityEntity, Long> roleSuitabilityRepository;

    private final Function<Integer, BaseEntity> baseEntityCreatorFunction;

    private final CurriedNamedRoleType<BaseEntity, RoleSuitabilityEntity> curriedRoleTypeFunction;

    private final Function<BaseEntity, RoleEntity> roleEntityFunction;

    private final Consumer<RoleEntity> postCreationRoleConsumer;

    private final KnowledgeDomainService knowledgeDomainService;

    private final WorkTaskTypeService workTaskTypeService;

    public RoleGenerator(JpaRepository<RoleEntity, Long> roleEntityLongJpaRepository, JpaRepository<RoleSuitabilityEntity, Long> suitabilityRepository, Function<Integer, BaseEntity> baseEntityCreatorFunction, CurriedNamedRoleType<BaseEntity, RoleSuitabilityEntity> curriedRoleTypeFunction, Function<BaseEntity, RoleEntity> roleEntityFunction, Consumer<RoleEntity> postCreationRoleConsumer, ProviderRoleAvailabilityRepository providerRoleAvailabilityRepository, ProviderRoleTypeService providerRoleTypeService, PersonService personService, KnowledgeDomainService knowledgeDomainService, CycleSubspanRepository cycleSubspanRepository, WorkTaskTypeService workTaskTypeService) {
        this.roleRepository = roleEntityLongJpaRepository;
        this.roleSuitabilityRepository = suitabilityRepository;
        this.baseEntityCreatorFunction = baseEntityCreatorFunction;
        this.curriedRoleTypeFunction = curriedRoleTypeFunction;
        this.roleEntityFunction = roleEntityFunction;
        this.postCreationRoleConsumer = postCreationRoleConsumer;

        this.knowledgeDomainService = knowledgeDomainService;
        this.workTaskTypeService = workTaskTypeService;
    }

    public List<RoleEntity> generateRoles(Integer howMany, Long knowledgeDomainId, String providerRoleTypeName) {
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
        ))); // Work Task Type is same in both scenarios

        // Set up lists
        List<RoleSuitabilityEntity> suitabilityList = new ArrayList<>(); // List of referenced entity 1
        List<RoleEntity> providerRoles = new ArrayList<>(); // List of wrapper/dependent entity/bi-intersection entity 2




        // Create roles
        for (int i = 0; i < howMany; i++) {
            // Converts counter to base entities
            BaseEntity baseEntity = baseEntityCreatorFunction.apply(i);

            Function<WorkTaskType, RoleSuitabilityEntity> suitabilityFunction = curriedRoleTypeFunction.apply(baseEntity);
            entitiesFromDtoExampleList.stream().map(suitabilityFunction).forEach(suitabilityList::add);
            providerRoles.add(roleEntityFunction.apply(baseEntity));
        }

        // Save teachers and suitabilities
        roleSuitabilityRepository.saveAll(suitabilityList);
        List<RoleEntity> providerRolesSaved = roleRepository.saveAll(providerRoles);

        // GENERIC POST CREATION WORK
        providerRolesSaved.forEach(postCreationRoleConsumer);
        return providerRolesSaved;
    }



}
