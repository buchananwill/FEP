package com.futuredyme.ServiceLayers.V2.Controllers.Party.Roles;

import com.futuredyme.Dto.PersonDto;
import com.futuredyme.Dto.Generic.Tertiary.ProviderRoleDto;
import com.futuredyme.Dto.RolePostRequest;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Services.Party.Roles.Provider.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(ProviderRoleController.PROVIDER_ROLES_ENDPOINT)
public class ProviderRoleController {

    public static final String PROVIDER_ROLES_ENDPOINT = ApiV2.API_V_2 + "/providerRoles";

    private final ProviderRoleService providerRoleService;

    private final ProviderRolePostRequestHandler providerRolePostRequestHandler;

    public ProviderRoleController(ProviderRoleService providerRoleService, ProviderRolePostRequestHandler providerRolePostRequestHandler) {
        this.providerRoleService = providerRoleService;
        this.providerRolePostRequestHandler = providerRolePostRequestHandler;
    }

    private static final Logger logger = LoggerFactory.getLogger(ProviderRoleController.class);

    @PostMapping("/generate/{providerRoleTypeName}")
    public ResponseEntity<Map<Long, List<ProviderRoleDto>>> generateProviderRoles(@RequestBody Map<Long, Integer> knowledgeDomainCountMap, @PathVariable String providerRoleTypeName) {
        return ResponseEntity.ok(providerRoleService.generateProviderRolesFromKnowledgeDomainMap(knowledgeDomainCountMap, providerRoleTypeName));
    }

    @PostMapping("/createFromRolePostRequest")
    public ResponseEntity<List<ProviderRoleDto>> createFromPostRequest(@RequestBody RolePostRequest<PersonDto> request) {
                    return ResponseEntity.ok(providerRolePostRequestHandler.handleSinglePostRequest(request));

    }
    @PostMapping("/createFromRolePostRequestBatch")
    public ResponseEntity<?> createFromPostRequest(@RequestBody List<RolePostRequest<PersonDto>> requests) {
                    providerRolePostRequestHandler.handleBatchPostRequest(requests);
                    return ResponseEntity.ok().build();

    }
}
