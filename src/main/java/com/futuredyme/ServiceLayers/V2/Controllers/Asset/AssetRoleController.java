package com.futuredyme.ServiceLayers.V2.Controllers.Asset;

import com.futuredyme.Dto.Generic.Secondary.AssetDto;
import com.futuredyme.Dto.RolePostRequest;
import com.futuredyme.Dto.Generic.Secondary.AssetRoleDto;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Services.Asset.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(AssetRoleController.ASSET_ROLE_CONTROLLER_ENDPOINT)
public class AssetRoleController {

    private static final Logger logger = LoggerFactory.getLogger(AssetRoleController.class);
    public static final String ASSET_ROLE_CONTROLLER_ENDPOINT = ApiV2.API_V_2 + "/assets/roles";

    private final AssetRoleService assetRoleService;
    private final AssetRolePostRequestHandler assetRolePostRequestHandler;

    public AssetRoleController(AssetRoleService assetRoleService, AssetRolePostRequestHandler assetRolePostRequestHandler) {
        this.assetRoleService = assetRoleService;
        this.assetRolePostRequestHandler = assetRolePostRequestHandler;
    }



    @PostMapping("/generate/{assetRoleTypeName}")
    public ResponseEntity<Map<Long, List<AssetRoleDto>>> generateAssetRoles(@RequestBody Map<Long, Integer> knowledgeDomainCountMap, @PathVariable String assetRoleTypeName, @RequestParam(defaultValue = "false") Boolean isMoveable, @RequestParam(defaultValue = "room") String assetTypeName) {
        return ResponseEntity.ok(assetRoleService.generateAssetRolesFromKnowledgeDomainMap(knowledgeDomainCountMap, assetRoleTypeName, isMoveable, assetTypeName));
    }

    @PostMapping("/createFromRolePostRequest")
    public ResponseEntity<List<AssetRoleDto>> createFromPostRequest(@RequestBody RolePostRequest<AssetDto> request) {
        return ResponseEntity.ok(assetRolePostRequestHandler.handleSinglePostRequest(request));


    }
    @PostMapping("/createFromRolePostRequestBatch")
    public ResponseEntity<List<AssetRoleDto>> createFromPostRequest(@RequestBody List<RolePostRequest<AssetDto>> requests) {
                    assetRolePostRequestHandler.handleBatchPostRequest(requests);
                    return ResponseEntity.ok().build();

    }

}
