package com.futuredyme.ServiceLayers.V2.Controllers.Party.Roles;

import com.futuredyme.Dto.Generic.Tertiary.UserRoleDto;
import com.futuredyme.Dto.Generic.Types.UserRoleTypeDto;
import com.futuredyme.Dto.HierarchyEnrollmentRequest;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRoleType;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeriesEnrollmentDto;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudBatchWithTypeController;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseBatchService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseWithTypeService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BatchWithTypeService;
import com.futuredyme.ServiceLayers.V2.Interfaces.TypeService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.User.UserRoleBatchService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.User.UserRoleService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.User.UserRoleTypeBatchService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.User.UserRoleTypeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/userRoles")
public class UserRoleController extends AbstractCrudBatchWithTypeController<UserRole, UserRoleDto, Long, UserRoleType, UserRoleTypeDto> {

    private static final Logger logger = LoggerFactory.getLogger(UserRoleController.class);

    private final UserRoleBatchService userRoleBatchService;

    private final UserRoleTypeBatchService userRoleTypeBatchService;

    private final UserRoleTypeService userRoleTypeService;

    private final UserRoleService userRoleService;

    public UserRoleController(UserRoleBatchService userRoleBatchService, UserRoleTypeBatchService userRoleTypeBatchService, UserRoleTypeService userRoleTypeService, UserRoleService userRoleService) {
        this.userRoleBatchService = userRoleBatchService;
        this.userRoleTypeBatchService = userRoleTypeBatchService;
        this.userRoleTypeService = userRoleTypeService;
        this.userRoleService = userRoleService;
    }

    @Override
    protected BatchWithTypeService<UserRole, UserRoleDto, Long, UserRoleType, UserRoleTypeDto> getBatchingService() {
        return userRoleBatchService;
    }

    @Override
    protected BaseBatchService<UserRoleType, UserRoleTypeDto, Long> getTypeBatchingService() {
        return userRoleTypeBatchService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @Override
    protected TypeService<UserRole, UserRoleType, UserRoleTypeDto> getTypeService() {
        return userRoleTypeService;
    }

    @Override
    protected BaseWithTypeService<UserRole, UserRoleDto, Long, UserRoleType, UserRoleTypeDto> getBaseWithTypeService() {
        return userRoleService;
    }

    @PostMapping("/enrollInHierarchy")
    public ResponseEntity<List<WorkProjectSeriesEnrollmentDto>> enrollInHierarchy(@RequestBody HierarchyEnrollmentRequest request) {
        return processResponseWithDefaultErrorHandling(
                () -> ResponseEntity.ok(userRoleService.enrollUsersInHierarchy(request)),
                getLogger()
        );
    }

}
