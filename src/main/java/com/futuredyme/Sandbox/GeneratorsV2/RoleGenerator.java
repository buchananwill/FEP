package com.futuredyme.Sandbox.GeneratorsV2;


import com.futuredyme.Dto.Generic.Types.WorkTaskTypeDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.ServiceLayers.Repositories.CycleSubspanRepository;
import com.futuredyme.ServiceLayers.V2.Services.Party.Person.PersonService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.ProviderRoleAvailabilityRepository;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.ProviderRoleTypeService;
import com.futuredyme.ServiceLayers.V2.Services.ServiceCategory.KnowledgeDomainService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.WorkTaskTypeService;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;


public class RoleGenerator<BaseEntity, RoleEntity, RoleSuitabilityEntity> {
    private final JpaRepository<RoleEntity, Long> roleRepository;
    private final JpaRepository<RoleSuitabilityEntity, Long> roleSuitabilityRepository;

    private final Function<Integer, BaseEntity> baseEntityCreatorFunction;

    private final CurriedNamedRoleType<BaseEntity, RoleSuitabilityEntity> curriedRoleTypeFunction;

    private final Function<BaseEntity, RoleEntity> roleEntityFunction;

    private final Consumer<List<RoleEntity>> postCreationRoleConsumer;

    private final KnowledgeDomainService knowledgeDomainService;

    private final WorkTaskTypeService workTaskTypeService;

    public RoleGenerator(JpaRepository<RoleEntity, Long> roleEntityLongJpaRepository, JpaRepository<RoleSuitabilityEntity, Long> suitabilityRepository, Function<Integer, BaseEntity> baseEntityCreatorFunction, CurriedNamedRoleType<BaseEntity, RoleSuitabilityEntity> curriedRoleTypeFunction, Function<BaseEntity, RoleEntity> roleEntityFunction, Consumer<List<RoleEntity>> postCreationRoleConsumer, KnowledgeDomainService knowledgeDomainService, WorkTaskTypeService workTaskTypeService) {
        this.roleRepository = roleEntityLongJpaRepository;
        this.roleSuitabilityRepository = suitabilityRepository;
        this.baseEntityCreatorFunction = baseEntityCreatorFunction;
        this.curriedRoleTypeFunction = curriedRoleTypeFunction;
        this.roleEntityFunction = roleEntityFunction;
        this.postCreationRoleConsumer = postCreationRoleConsumer;

        this.knowledgeDomainService = knowledgeDomainService;
        this.workTaskTypeService = workTaskTypeService;
    }

    public List<RoleEntity> generateRoles(Integer howMany, Long knowledgeDomainId) {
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
        List<RoleEntity> roleEntities = new ArrayList<>(); // List of wrapper/dependent entity/bi-intersection entity 2




        // Create roles
        for (int i = 0; i < howMany; i++) {
            // Converts counter to base entities
            BaseEntity baseEntity = baseEntityCreatorFunction.apply(i);

            Function<WorkTaskType, RoleSuitabilityEntity> suitabilityFunction = curriedRoleTypeFunction.apply(baseEntity);
            entitiesFromDtoExampleList.stream().map(suitabilityFunction).forEach(suitabilityList::add);
            roleEntities.add(roleEntityFunction.apply(baseEntity));
        }

        // Save roles and suitabilities
        roleSuitabilityRepository.saveAll(suitabilityList);
        List<RoleEntity> roleEntitiesSaved = roleRepository.saveAll(roleEntities);

        // GENERIC POST CREATION WORK
        postCreationRoleConsumer.accept(roleEntitiesSaved);
        return roleEntitiesSaved;
    }



}
