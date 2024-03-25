package com.futuredyme.ServiceLayers.Controllers.Generic;

import com.futuredyme.ServiceLayers.Dto.Generic.AssetDto;
import com.futuredyme.ServiceLayers.Dto.Generic.GraphDto;
import com.futuredyme.ServiceLayers.Services.Academic.PremisesService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(value = "/api/assets")
public class AssetController {

    private final PremisesService premisesService;

    public AssetController(PremisesService premisesService) {
        this.premisesService = premisesService;
    }

    @GetMapping("/premises/graph")
    public GraphDto<AssetDto> getPremises() {
        return premisesService.getPremises();
    }

    @GetMapping("/premises/graph/byRootName/{name}")
    public ResponseEntity<GraphDto<AssetDto>> getPremisesGraphByRootName(@PathVariable String name) {
        return ResponseEntity.ok(premisesService.getPremisesGraphByRootName(name));
    }

    @PatchMapping("/premises")
    public ResponseEntity<List<AssetDto>> patchAssetsExcludingGraph(@RequestBody List<AssetDto> assetDtoList) {
        return ResponseEntity.ok(premisesService.patchPremises(assetDtoList));
    }

}
