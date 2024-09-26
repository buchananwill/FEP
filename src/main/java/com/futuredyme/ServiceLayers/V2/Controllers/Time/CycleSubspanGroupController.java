package com.futuredyme.ServiceLayers.V2.Controllers.Time;

import com.futuredyme.Dto.CycleSubspanWithJoinsListDto;
import com.futuredyme.Dto.Generic.Primary.CycleSubspanGroupDto;
import com.futuredyme.Dto.Generic.Tertiary.CycleSubspanGroupEditDto;
import com.futuredyme.Dto.Generic.Tertiary.CycleSubspanJoinDto;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Entities.Time.CycleSubspanJoin;
import com.futuredyme.EntityViews.time.CycleSubspanGroupViewDto;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudBatchController;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudControllerForCollections;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseBatchService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseService;
import com.futuredyme.ServiceLayers.V2.Interfaces.CollectionBatchService;
import com.futuredyme.ServiceLayers.V2.Services.Time.CycleSubspanGroupBatchService;
import com.futuredyme.ServiceLayers.V2.Services.Time.CycleSubspanGroupService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping(ApiV2.API_V_2 + "/time/cycleSubspanGroups")
@RestController
public class CycleSubspanGroupController extends AbstractCrudBatchController<CycleSubspanGroup, CycleSubspanGroupDto, Long> {

    private final CycleSubspanGroupService cycleSubspanGroupService;

    private static final Logger logger = LoggerFactory.getLogger(CycleSubspanGroupController.class);
    private final CycleSubspanGroupBatchService cycleSubspanGroupBatchService;

    public CycleSubspanGroupController(CycleSubspanGroupService cycleSubspanGroupService, CycleSubspanGroupBatchService cycleSubspanGroupBatchService) {
        this.cycleSubspanGroupService = cycleSubspanGroupService;
        this.cycleSubspanGroupBatchService = cycleSubspanGroupBatchService;
    }

    @Override
    protected BaseService<CycleSubspanGroup, CycleSubspanGroupDto, Long> getBaseService() {
        return null;
    }

    @Override
    protected Logger getLogger() {
        return logger;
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

    @Override
    protected BaseBatchService<CycleSubspanGroup, CycleSubspanGroupDto, Long> getBatchingService() {
        return cycleSubspanGroupBatchService;
    }

    @GetMapping("/cycleSubspanGroupView/{cycleId}")
    public ResponseEntity<List<CycleSubspanGroupViewDto>> getCycleSubspanGroupViewList(@PathVariable Long cycleId) {
        System.out.println(cycleId);
        return  ResponseEntity.ok(cycleSubspanGroupService.getGroupViewList(cycleId));
    }

}
