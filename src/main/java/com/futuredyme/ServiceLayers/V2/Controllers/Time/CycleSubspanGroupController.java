package com.futuredyme.ServiceLayers.V2.Controllers.Time;

import com.futuredyme.Dto.Generic.Primary.CycleSubspanGroupDto;
import com.futuredyme.Dto.Generic.Tertiary.CycleSubspanGroupEditDto;
import com.futuredyme.EntityViews.time.CycleSubspanGroupViewDto;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Services.Time.CycleSubspanGroupBatchService;
import com.futuredyme.ServiceLayers.V2.Services.Time.CycleSubspanGroupService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping(ApiV2.API_V_2 + "/time/cycleSubspanGroups")
@RestController
public class CycleSubspanGroupController {

    private final CycleSubspanGroupService cycleSubspanGroupService;

    public CycleSubspanGroupController(CycleSubspanGroupService cycleSubspanGroupService, CycleSubspanGroupBatchService cycleSubspanGroupBatchService) {
        this.cycleSubspanGroupService = cycleSubspanGroupService;
    }

    @GetMapping("/cycleSubspanGroupEditList/{cycleId}")
    public ResponseEntity<List<CycleSubspanGroupEditDto>> getCycleSubspanGroupEditList(@PathVariable Long cycleId) {
        return  ResponseEntity.ok(cycleSubspanGroupService.getGroupEditList(cycleId));
    }
    @PutMapping("/cycleSubspanGroupEditList")
    public ResponseEntity<List<CycleSubspanGroupEditDto>> putCycleSubspanGroupEditList(@RequestBody List<CycleSubspanGroupEditDto> dtoList) {
        return ResponseEntity.ok(cycleSubspanGroupService.putGroupEditList(dtoList));
    }

    @PostMapping("/generateByContiguous/{cycleId}")
    public ResponseEntity<List<CycleSubspanGroupDto>> generateByContiguous(@PathVariable Long cycleId) {
        return ResponseEntity.ok(cycleSubspanGroupService.generateDefaultContiguousCycleSubspanGroups(cycleId));
    }

    @GetMapping("/cycleSubspanGroupView/{cycleId}")
    public ResponseEntity<List<CycleSubspanGroupViewDto>> getCycleSubspanGroupViewList(@PathVariable Long cycleId) {
        System.out.println(cycleId);
        return  ResponseEntity.ok(cycleSubspanGroupService.getGroupViewList(cycleId));
    }

}
