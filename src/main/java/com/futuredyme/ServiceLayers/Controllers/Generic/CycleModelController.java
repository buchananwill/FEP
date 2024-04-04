package com.futuredyme.ServiceLayers.Controllers.Generic;

import com.futuredyme.ServiceLayers.Dto.Generic.Primary.CycleDto;
import com.futuredyme.ServiceLayers.Dto.Generic.Secondary.CycleSubspanDto;
import com.futuredyme.ServiceLayers.Services.Generic.CycleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/cycleModel")
public class CycleModelController {

    private final CycleService cycleService;

    public CycleModelController(CycleService cycleService) {
        this.cycleService = cycleService;
    }

    @GetMapping(value = "/{cycleId}/cycleSubspans")
    public ResponseEntity<List<CycleSubspanDto>> getAllCycleSubspans(@PathVariable Long cycleId) {
        return ResponseEntity.ok(cycleService.getAllCycleSubspans(cycleId));
    }
    @GetMapping(value = "/{cycleId}")
    public ResponseEntity<CycleDto> getCycleModel(@PathVariable Long cycleId) {
        return ResponseEntity.ok(cycleService.getCycleModel(cycleId));
    }
}
