package com.futuredyme.ServiceLayers.V2.Services.Party.Roles.User;

import com.futuredyme.Dto.Generic.Tertiary.UserRoleDto;
import com.futuredyme.Dto.Generic.Types.UserRoleTypeDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRoleType;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRoleTypeRepository;
import com.futuredyme.Entities.ServiceCategory.ServiceCategory;
import com.futuredyme.ServiceLayers.Repositories.PartyRepository;
import com.futuredyme.ServiceLayers.Repositories.UserRoleRepository;
import com.futuredyme.ServiceLayers.V2.Interfaces.TypeService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseWithTypeService;
import com.futuredyme.ServiceLayers.V2.Services.ServiceCategory.ServiceCategoryService;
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

    private final ServiceCategoryService serviceCategoryService;

    private final PartyRepository partyRepository;

    public UserRoleService(UserRoleRepository userRoleRepository, UserRoleTypeRepository userRoleTypeRepository, UserRoleTypeService userRoleTypeService, ServiceCategoryService serviceCategoryService, PartyRepository partyRepository) {
        this.userRoleRepository = userRoleRepository;
        this.userRoleTypeService = userRoleTypeService;
        this.serviceCategoryService = serviceCategoryService;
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
            ServiceCategory serviceCategory = serviceCategoryService.getEntityById(userRoleDto.serviceCategoryId());
            return createUserRole(userRoleType, serviceCategory, party);
        });
    }

    @NotNull
    public static UserRole createUserRole(UserRoleType userRoleType, ServiceCategory serviceCategory, Party party) {
        UserRole userRole = new UserRole(serviceCategory, party);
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
