package com.futuredyme.ServiceLayers.Controllers.V1;

import com.futuredyme.Entities.Closures.CircularHierarchyException;
import com.futuredyme.Dto.Generic.Graph.GraphDto;
import com.futuredyme.Dto.Generic.Graph.GraphDtoPutRequestBody;
import com.futuredyme.Dto.Generic.Parameterized.IntersectionTableRequestBody;
import com.futuredyme.Dto.Generic.Secondary.AssetDto;
import com.futuredyme.Dto.Generic.Tertiary.AssetRoleWorkTaskSuitabilityDto;
import com.futuredyme.ServiceLayers.Services.Academic.PremisesService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(value = "/api/assets")
public class PremisesController {

    private final PremisesService premisesService;

    public PremisesController(PremisesService premisesService) {
        this.premisesService = premisesService;
    }

    @GetMapping("/premises/graph")
    public GraphDto<AssetDto> getPremises() {
        return premisesService.getPremisesGraph();
    }

    @PutMapping("/premises/graph")
    public ResponseEntity<Object> putOrganizations(@RequestBody GraphDtoPutRequestBody<AssetDto> assetGraphDto) {
        try {
            GraphDto<AssetDto> graphDto = premisesService.putGraphDto(assetGraphDto);
            return ResponseEntity.ok(graphDto);
        } catch (CircularHierarchyException e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("message", e.getMessage());
            errorResponse.put("originalGraph", assetGraphDto.getGraphDto());

            // Returning the error response with a 400 Bad Request status
            return ResponseEntity.badRequest().body(errorResponse);
        }
    }

    @GetMapping("/premises/graph/byRootId/{id}")
    public ResponseEntity<GraphDto<AssetDto>> getPremisesGraphByRootName(@PathVariable Long id) {
        return ResponseEntity.ok(premisesService.getPremisesGraphByRootId(id));
    }
    @PostMapping("/assetRoleSuitabilities/intersectionTable")
    public ResponseEntity<Map<Long, List<AssetRoleWorkTaskSuitabilityDto>>> getPremisesByIntersectionTableBodyRequest(@RequestBody IntersectionTableRequestBody<Long, Long> assetIdAndWorkTaskTypeIdRequest) {
        return ResponseEntity.ok(premisesService.getAssetRoleSuitabilitiesByIntersection(assetIdAndWorkTaskTypeIdRequest.idListTypeT(), assetIdAndWorkTaskTypeIdRequest.idListTypeU()));
    }

    @PatchMapping("/assetRoleSuitabilities")
    public ResponseEntity<List<AssetRoleWorkTaskSuitabilityDto>> patchAssetRoleSuitabilities(@RequestBody List<AssetRoleWorkTaskSuitabilityDto> assetRoleWorkTaskSuitabilityDtoList) {
        return ResponseEntity.ok(premisesService.patchAssetRoleSuitabilities(assetRoleWorkTaskSuitabilityDtoList));
    }

    @PatchMapping("/premises")
    public ResponseEntity<List<AssetDto>> patchAssetsExcludingGraph(@RequestBody List<AssetDto> assetDtoList) {
        return ResponseEntity.ok(premisesService.patchPremises(assetDtoList));
    }

}
