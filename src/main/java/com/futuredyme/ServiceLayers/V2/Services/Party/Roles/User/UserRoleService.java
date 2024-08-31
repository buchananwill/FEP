package com.futuredyme.ServiceLayers.V2.Services.Party.Roles.User;

import com.futuredyme.Dto.Generic.Tertiary.UserRoleDto;
import com.futuredyme.Dto.Generic.Types.UserRoleTypeDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRoleType;
import com.futuredyme.ServiceLayers.Repositories.UserRoleTypeRepository;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeLevelSeries;
import com.futuredyme.ServiceLayers.Repositories.PartyRepository;
import com.futuredyme.ServiceLayers.Repositories.UserRoleRepository;
import com.futuredyme.ServiceLayers.V2.Interfaces.TypeService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseWithTypeService;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeLevelSeriesService;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.function.BiFunction;
import java.util.function.Function;

@Service
public class UserRoleService extends AbstractBaseWithTypeService<UserRole, UserRoleDto, Long, UserRoleType, UserRoleTypeDto> {

    private final UserRoleRepository userRoleRepository;

    private final UserRoleTypeService userRoleTypeService;

    private final KnowledgeLevelSeriesService knowledgeLevelSeriesService;

    private final PartyRepository partyRepository;

    public UserRoleService(UserRoleRepository userRoleRepository, UserRoleTypeRepository userRoleTypeRepository, UserRoleTypeService userRoleTypeService, KnowledgeLevelSeriesService knowledgeLevelSeriesService, PartyRepository partyRepository) {
        this.userRoleRepository = userRoleRepository;
        this.userRoleTypeService = userRoleTypeService;
        this.knowledgeLevelSeriesService = knowledgeLevelSeriesService;
        this.partyRepository = partyRepository;
    }

    @Override
    protected JpaRepository<UserRole, Long> getRepository() {
        return userRoleRepository;
    }

    @Override
    protected JpaSpecificationExecutor<UserRole> getSpecificationExecutor() {
        return userRoleRepository;
    }

    @Override
    protected TypeService<UserRole, UserRoleType, UserRoleTypeDto> getTypeService() {
        return userRoleTypeService;
    }

    @Override
    protected BiFunction<UserRoleType, UserRoleDto, UserRole> getCreateEntityWithTypeAndDtoFunction() {
        return ((userRoleType, userRoleDto) -> {
            Party party = partyRepository.findById(userRoleDto.partyId()).orElseThrow();
            KnowledgeLevelSeries knowledgeLevelSeries = knowledgeLevelSeriesService.getEntityById(userRoleDto.knowledgeLevelSeriesId());
            return createUserRole(userRoleType, knowledgeLevelSeries, party);
        });
    }

    @NotNull
    public static UserRole createUserRole(UserRoleType userRoleType, KnowledgeLevelSeries knowledgeLevelSeries, Party party) {
        UserRole userRole = new UserRole(knowledgeLevelSeries, party);
        userRole.setType(userRoleType);
        return userRole;
    }


    @Override
    protected Function<UserRoleDto, UserRoleTypeDto> getTypeDtoFromDtoExtractor() {
        return UserRoleDto::userRoleType;
    }

    @Override
    protected PatchFromDto<UserRole, UserRoleDto> getPatchWithoutType() {
        return (userRole, userRoleDto) -> {
            userRole.setName(userRoleDto.name());
            return userRole;
        };
    }




}
