package com.futuredyme.ServiceLayers.Controllers.V1;

import com.futuredyme.Dto.Bespoke.CycleWithCycleSubspanListDto;
import com.futuredyme.Dto.Generic.Tertiary.CycleSubspanLeanDto;
import com.futuredyme.ServiceLayers.Services.Generic.CycleServiceV1;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/cycleModel")
public class CycleModelController {

    private final CycleServiceV1 cycleServiceV1;

    public CycleModelController(CycleServiceV1 cycleServiceV1) {
        this.cycleServiceV1 = cycleServiceV1;
    }

    @GetMapping(value = "/{cycleId}/cycleSubspans")
    public ResponseEntity<List<CycleSubspanLeanDto>> getAllCycleSubspans(@PathVariable Long cycleId) {
        return ResponseEntity.ok(cycleServiceV1.getAllCycleSubspans(cycleId));
    }
    @GetMapping(value = "/{cycleId}")
    public ResponseEntity<CycleWithCycleSubspanListDto> getCycleModel(@PathVariable Long cycleId) {
        return ResponseEntity.ok(cycleServiceV1.getCycleModel(cycleId));
    }
}
