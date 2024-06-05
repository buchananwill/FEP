package com.futuredyme.ServiceLayers.V2.Controllers.Time;

import com.futuredyme.Dto.Generic.Primary.CycleSubspanGroupDto;
import com.futuredyme.Dto.Generic.Tertiary.CycleSubspanGroupEditDto;
import com.futuredyme.Dto.Generic.Tertiary.CycleSubspanJoinDto;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Entities.Time.CycleSubspanJoin;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudControllerForCollections;
import com.futuredyme.ServiceLayers.V2.Interfaces.CollectionBatchService;
import com.futuredyme.ServiceLayers.V2.Services.Time.CycleSubspanGroupService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping(ApiV2.API_V_2 + "/time/cycleSubspanGroups")
@RestController
public class CycleSubspanGroupController extends AbstractCrudControllerForCollections<CycleSubspanGroup, CycleSubspanGroupDto, CycleSubspanJoin, CycleSubspan, Long, CycleSubspanJoinDto> {

    private final CycleSubspanGroupService cycleSubspanGroupService;

    private static final Logger logger = LoggerFactory.getLogger(CycleSubspanGroupController.class);

    public CycleSubspanGroupController(CycleSubspanGroupService cycleSubspanGroupService) {
        this.cycleSubspanGroupService = cycleSubspanGroupService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @Override
    protected CollectionBatchService<CycleSubspanGroup, CycleSubspanJoin, CycleSubspan, Long, CycleSubspanGroupDto, CycleSubspanJoinDto> getCollectionBatchService() {
        return cycleSubspanGroupService;
    }

    @GetMapping("/cycleSubspanGroupEditList/{cycleId}")
    public ResponseEntity<List<CycleSubspanGroupEditDto>> getCycleSubspanGroupEditList(@PathVariable Long cycleId) {
        return processResponseWithNotFoundSadPath(() -> ResponseEntity.ok(cycleSubspanGroupService.getGroupEditList(cycleId)),
                getLogger());
    }
    @PutMapping("/cycleSubspanGroupEditList")
    public ResponseEntity<List<CycleSubspanGroupEditDto>> putCycleSubspanGroupEditList(@RequestBody List<CycleSubspanGroupEditDto> dtoList) {
        return processResponseWithDefaultErrorHandling(() -> ResponseEntity.ok(cycleSubspanGroupService.putGroupEditList(dtoList)), getLogger());
    }

    @PostMapping("/generateByContiguous/{cycleId}")
    public ResponseEntity<List<CycleSubspanGroupDto>> generateByContiguous(@PathVariable Long cycleId) {
        return processResponseWithDefaultErrorHandling(
                () -> ResponseEntity.ok(cycleSubspanGroupService.generateDefaultContiguousCycleSubspanGroups(cycleId)),
                getLogger()
        );
    }
}
