package com.futuredyme.ServiceLayers.V2.Services.Party.Roles.User;

import com.futuredyme.Dto.Generic.Types.UserRoleTypeDto;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRoleType;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRoleTypeClosure;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRoleTypeClosureRepository;
import com.futuredyme.ServiceLayers.Utils.Graph.GenericClosureService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractGraphService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

@Service
public class UserRoleTypeGraphService extends AbstractGraphService<UserRoleType, UserRoleTypeDto, UserRoleTypeClosure> {
    private final GenericClosureService<UserRoleType, UserRoleTypeClosure> userRoleTypeGenericClosureService;
    private final UserRoleTypeService userRoleTypeService;
    private final UserRoleTypeBatchService userRoleTypeBatchService;
    private final UserRoleTypeClosureRepository userRoleTypeClosureRepository;

    public UserRoleTypeGraphService(GenericClosureService<UserRoleType, UserRoleTypeClosure> userRoleTypeGenericClosureService, UserRoleTypeService userRoleTypeService, UserRoleTypeBatchService userRoleTypeBatchService,
                                    UserRoleTypeClosureRepository userRoleTypeClosureRepository) {
        this.userRoleTypeGenericClosureService = userRoleTypeGenericClosureService;
        this.userRoleTypeService = userRoleTypeService;
        this.userRoleTypeBatchService = userRoleTypeBatchService;
        this.userRoleTypeClosureRepository = userRoleTypeClosureRepository;
    }

    @Override
    protected Class<UserRoleType> getEntityClass() {
        return UserRoleType.class;
    }

    @Override
    protected Class<UserRoleTypeClosure> getEntityClosureClass() {
        return UserRoleTypeClosure.class;
    }

    @Override
    protected GenericClosureService<UserRoleType, UserRoleTypeClosure> getGenericClosureService() {
        return userRoleTypeGenericClosureService;
    }

    @Override
    protected AbstractBaseService<UserRoleType, UserRoleTypeDto, Long> getBaseService() {
        return userRoleTypeService;
    }

    @Override
    protected AbstractBatchService<UserRoleType, UserRoleTypeDto, Long> getBatchingService() {
        return userRoleTypeBatchService;
    }

    @Override
    protected JpaRepository<UserRoleTypeClosure, Long> getClosureRepository() {
        return userRoleTypeClosureRepository;
    }
}
