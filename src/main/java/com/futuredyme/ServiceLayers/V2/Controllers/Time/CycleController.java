package com.futuredyme.ServiceLayers.V2.Controllers.Time;

import com.futuredyme.Dto.Generic.Primary.CycleInitDto;
import com.futuredyme.Dto.Generic.Primary.CycleDto;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Services.Time.CycleService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/time/cycles")
public class CycleController {

    private final CycleService cycleService;

    public CycleController(CycleService cycleService) {
        this.cycleService = cycleService;
    }

    @PostMapping("/createFromInitDto")
    public ResponseEntity<CycleDto> createFromInitDto(@RequestBody CycleInitDto initDto) {
        return ResponseEntity.ok(cycleService.createFromInitDto(initDto));
    }
}
