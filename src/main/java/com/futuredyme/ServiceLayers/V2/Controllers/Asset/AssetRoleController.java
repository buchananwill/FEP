package com.futuredyme.ServiceLayers.V2.Controllers.Asset;

import com.futuredyme.Dto.Generic.Primary.PersonDto;
import com.futuredyme.Dto.Generic.Secondary.AssetDto;
import com.futuredyme.Dto.RolePostRequest;
import com.futuredyme.Entities.Roles.Asset.AssetRole;
import com.futuredyme.Dto.Generic.Secondary.AssetRoleDto;
import com.futuredyme.Entities.Roles.Asset.AssetRoleType;
import com.futuredyme.Dto.Generic.Types.AssetRoleTypeDto;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudBatchWithTypeController;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseBatchService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseWithTypeService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BatchWithTypeService;
import com.futuredyme.ServiceLayers.V2.Interfaces.TypeService;
import com.futuredyme.ServiceLayers.V2.Services.Asset.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(AssetRoleController.ASSET_ROLE_CONTROLLER_ENDPOINT)
public class AssetRoleController extends AbstractCrudBatchWithTypeController<AssetRole, AssetRoleDto, Long, AssetRoleType, AssetRoleTypeDto> {

    private static final Logger logger = LoggerFactory.getLogger(AssetRoleController.class);
    public static final String ASSET_ROLE_CONTROLLER_ENDPOINT = ApiV2.API_V_2 + "/assets/roles";

    private final AssetRoleService assetRoleService;
    private final AssetRoleBatchService assetRoleBatchService;
    private final AssetRoleTypeService assetRoleTypeService;
    private final AssetRoleTypeBatchService assetRoleTypeBatchService;
    private final AssetRolePostRequestHandler assetRolePostRequestHandler;

    public AssetRoleController(AssetRoleService assetRoleService, AssetRoleBatchService assetRoleBatchService, AssetRoleTypeService assetRoleTypeService, AssetRoleTypeBatchService assetRoleTypeBatchService, AssetRolePostRequestHandler assetRolePostRequestHandler) {
        this.assetRoleService = assetRoleService;
        this.assetRoleBatchService = assetRoleBatchService;
        this.assetRoleTypeService = assetRoleTypeService;
        this.assetRoleTypeBatchService = assetRoleTypeBatchService;
        this.assetRolePostRequestHandler = assetRolePostRequestHandler;
    }

    @Override
    protected BatchWithTypeService<AssetRole, AssetRoleDto, Long, AssetRoleType, AssetRoleTypeDto> getBatchingService() {
        return assetRoleBatchService;
    }

    @Override
    protected BaseBatchService<AssetRoleType, AssetRoleTypeDto, Long> getTypeBatchingService() {
        return assetRoleTypeBatchService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @Override
    protected TypeService<AssetRole, AssetRoleType, AssetRoleTypeDto> getTypeService() {
        return assetRoleTypeService;
    }

    @Override
    protected BaseWithTypeService<AssetRole, AssetRoleDto, Long, AssetRoleType, AssetRoleTypeDto> getBaseWithTypeService() {
        return assetRoleService;
    }

    @PostMapping("/generate/{assetRoleTypeName}")
    public ResponseEntity<Map<Long, List<AssetRoleDto>>> generateAssetRoles(@RequestBody Map<Long, Integer> knowledgeDomainCountMap, @PathVariable String assetRoleTypeName, @RequestParam(defaultValue = "false") Boolean isMoveable, @RequestParam(defaultValue = "room") String assetTypeName) {
        return processResponseWithDefaultErrorHandling(
                () -> ResponseEntity.ok(assetRoleService.generateAssetRolesFromKnowledgeDomainMap(knowledgeDomainCountMap, assetRoleTypeName, isMoveable, assetTypeName)),
                getLogger()
        );
    }

    @PostMapping("/createFromRolePostRequest")
    public ResponseEntity<?> createFromPostRequest(@RequestBody RolePostRequest<AssetDto> request) {
        return processResponseWithDefaultErrorHandling(
                () -> {
                    assetRolePostRequestHandler.handlePostRequest(request);
                    return ResponseEntity.ok().build();
                },
                getLogger()
        );
    }
    @PostMapping("/createFromRolePostRequestBulk")
    public ResponseEntity<?> createFromPostRequest(@RequestBody List<RolePostRequest<AssetDto>> requests) {
        return processResponseWithDefaultErrorHandling(
                () -> {
                    requests.forEach(assetRolePostRequestHandler::handlePostRequest);
                    return ResponseEntity.ok().build();
                },
                getLogger()
        );
    }

}
