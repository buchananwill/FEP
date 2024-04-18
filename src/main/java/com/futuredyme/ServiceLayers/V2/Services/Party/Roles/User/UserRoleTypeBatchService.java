package com.futuredyme.ServiceLayers.V2.Services.Party.Roles.User;

import com.futuredyme.Dto.Generic.Types.UserRoleTypeDto;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRoleType;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import org.springframework.stereotype.Service;

@Service
public class UserRoleTypeBatchService extends AbstractBatchService<UserRoleType, UserRoleTypeDto, Long> {

    private final UserRoleTypeService userRoleTypeService;

    public UserRoleTypeBatchService(UserRoleTypeService userRoleTypeService) {
        this.userRoleTypeService = userRoleTypeService;
    }

    @Override
    protected AbstractBaseService<UserRoleType, UserRoleTypeDto, Long> getAbstractBaseService() {
        return userRoleTypeService;
    }
}
