package com.futuredyme.ServiceLayers.V2.Controllers.Party.Roles;

import com.futuredyme.Dto.Generic.Primary.PersonDto;
import com.futuredyme.Dto.Generic.Tertiary.ProviderRoleDto;
import com.futuredyme.Dto.Generic.Types.ProviderRoleTypeDto;
import com.futuredyme.Dto.RolePostRequest;
import com.futuredyme.Entities.Party.Person.Person;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRoleType;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudBatchWithTypeController;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseBatchService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseWithTypeService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BatchWithTypeService;
import com.futuredyme.ServiceLayers.V2.Interfaces.TypeService;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(ProviderRoleController.PROVIDER_ROLES_ENDPOINT)
public class ProviderRoleController extends AbstractCrudBatchWithTypeController<
        ProviderRole,
        ProviderRoleDto,
        Long,
        ProviderRoleType,
        ProviderRoleTypeDto
        > {

    public static final String PROVIDER_ROLES_ENDPOINT = ApiV2.API_V_2 + "/providerRoles";
    private final ProviderRoleBatchService providerRoleBatchService;

    private final ProviderRoleService providerRoleService;

    private final ProviderRoleTypeService providerRoleTypeService;
    private final ProviderRoleTypeBatchService providerRoleTypeBatchService;
    private final ProviderRolePostRequestHandler providerRolePostRequestHandler;

    public ProviderRoleController(ProviderRoleBatchService providerRoleBatchService, ProviderRoleService providerRoleService, ProviderRoleTypeService providerRoleTypeService, ProviderRoleTypeBatchService providerRoleTypeBatchService, ProviderRolePostRequestHandler providerRolePostRequestHandler) {
        this.providerRoleBatchService = providerRoleBatchService;
        this.providerRoleService = providerRoleService;
        this.providerRoleTypeService = providerRoleTypeService;
        this.providerRoleTypeBatchService = providerRoleTypeBatchService;
        this.providerRolePostRequestHandler = providerRolePostRequestHandler;
    }

    private static final Logger logger = LoggerFactory.getLogger(ProviderRoleController.class);
    @Override
    protected BatchWithTypeService<ProviderRole, ProviderRoleDto, Long, ProviderRoleType, ProviderRoleTypeDto> getBatchingService() {
        return providerRoleBatchService;
    }

    @Override
    protected BaseBatchService<ProviderRoleType, ProviderRoleTypeDto, Long> getTypeBatchingService() {
        return providerRoleTypeBatchService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @Override
    protected TypeService<ProviderRole, ProviderRoleType, ProviderRoleTypeDto> getTypeService() {
        return providerRoleTypeService;
    }

    @Override
    protected BaseWithTypeService<ProviderRole, ProviderRoleDto, Long, ProviderRoleType, ProviderRoleTypeDto> getBaseWithTypeService() {
        return providerRoleService;
    }

    @PostMapping("/generate/{providerRoleTypeName}")
    public ResponseEntity<Map<Long, List<ProviderRoleDto>>> generateProviderRoles(@RequestBody Map<Long, Integer> knowledgeDomainCountMap, @PathVariable String providerRoleTypeName) {
        return processResponseWithDefaultErrorHandling(
                () -> ResponseEntity.ok(providerRoleService.generateProviderRolesFromKnowledgeDomainMap(knowledgeDomainCountMap, providerRoleTypeName)),
                getLogger()
        );
    }

    @PostMapping("/createFromRolePostRequest")
    public ResponseEntity<?> createFromPostRequest(@RequestBody RolePostRequest<PersonDto> request) {
        return processResponseWithDefaultErrorHandling(
                () -> {
                    providerRolePostRequestHandler.handlePostRequest(request);
                    return ResponseEntity.ok().build();
                },
                getLogger()
        );
    }
    @PostMapping("/createFromRolePostRequestBulk")
    public ResponseEntity<?> createFromPostRequest(@RequestBody List<RolePostRequest<PersonDto>> requests) {
        return processResponseWithDefaultErrorHandling(
                () -> {
                    requests.forEach(providerRolePostRequestHandler::handlePostRequest);
                    return ResponseEntity.ok().build();
                },
                getLogger()
        );
    }
}
