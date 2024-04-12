package com.futuredyme.ServiceLayers.Controllers.V1;

import com.futuredyme.Dto.Generic.Primary.CycleWithCycleSubspanListDto;
import com.futuredyme.Dto.Generic.Secondary.CycleSubspanLeanDto;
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
    public ResponseEntity<List<CycleSubspanLeanDto>> getAllCycleSubspans(@PathVariable Long cycleId) {
        return ResponseEntity.ok(cycleService.getAllCycleSubspans(cycleId));
    }
    @GetMapping(value = "/{cycleId}")
    public ResponseEntity<CycleWithCycleSubspanListDto> getCycleModel(@PathVariable Long cycleId) {
        return ResponseEntity.ok(cycleService.getCycleModel(cycleId));
    }
}
