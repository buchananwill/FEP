package com.futuredyme.ServiceLayers.V2.Controllers.Time;

import com.futuredyme.Dto.Time.SpecialRead.CycleSubspanWithJoinsListDto;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Services.Time.CycleSubspanBatchService;
import com.futuredyme.ServiceLayers.V2.Services.Time.CycleSubspanService;
import com.futuredyme.ServiceLayers.V2.Services.Time.TimeSpanBatchService;
import com.futuredyme.ServiceLayers.V2.Services.Time.TimeSpanService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/time/cycleSubspans")
public class CycleSubspanController {

    private final CycleSubspanService cycleSubspanService;

    public CycleSubspanController(CycleSubspanService cycleSubspanService, CycleSubspanBatchService cycleSubspanBatchService, TimeSpanService timeSpanService, TimeSpanBatchService timeSpanBatchService) {
        this.cycleSubspanService = cycleSubspanService;
    }


    @GetMapping("/cycleSubspansWithJoinsList/{cycleId}")
    public ResponseEntity<List<CycleSubspanWithJoinsListDto>> getCycleSubspanWithJoinsListDtos(@PathVariable Long cycleId) {
        System.out.println(cycleId);
        return  ResponseEntity.ok(cycleSubspanService.getCycleSubspansWithJoinsListDtos(cycleId));
    }


}
