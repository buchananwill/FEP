package com.futuredyme.ServiceLayers.V2.Services.Party.Roles.User;

import com.futuredyme.Dto.Generic.Tertiary.UserRoleDto;
import com.futuredyme.Dto.Generic.Types.UserRoleTypeDto;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRoleType;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseWithTypeService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchWithTypeService;
import org.springframework.stereotype.Service;

import java.util.function.BiConsumer;
import java.util.function.Function;

@Service
public class UserRoleBatchService extends AbstractBatchWithTypeService<UserRole, UserRoleDto, Long, UserRoleType, UserRoleTypeDto> {

    private final UserRoleTypeBatchService userRoleTypeBatchService;

    private final UserRoleService userRoleService;

    public UserRoleBatchService(UserRoleTypeBatchService userRoleTypeBatchService, UserRoleService userRoleService) {
        this.userRoleTypeBatchService = userRoleTypeBatchService;
        this.userRoleService = userRoleService;
    }

    @Override
    protected AbstractBaseWithTypeService<UserRole, UserRoleDto, Long, UserRoleType, UserRoleTypeDto> getBaseWithTypeService() {
        return userRoleService;
    }

    @Override
    protected AbstractBatchService<UserRoleType, UserRoleTypeDto, Long> getBatchServiceForType() {
        return userRoleTypeBatchService;
    }

    @Override
    protected Function<UserRoleDto, UserRoleTypeDto> getTypeDtoAccessor() {
        return UserRoleDto::userRoleType;
    }

    @Override
    protected BiConsumer<UserRole, UserRoleType> getEntityTypeSetter() {
        return UserRole::setType;
    }
}
