package com.futuredyme.ServiceLayers.V2.Controllers.Time;

import com.futuredyme.Dto.Generic.Tertiary.TimeSpanDto;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Dto.Generic.Tertiary.CycleSubspanDto;
import com.futuredyme.Dto.CycleSubspanWithJoinsListDto;
import com.futuredyme.Entities.Time.TimeSpan;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudBatchWithTypeController;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseBatchService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseWithTypeService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BatchWithTypeService;
import com.futuredyme.ServiceLayers.V2.Interfaces.TypeService;
import com.futuredyme.ServiceLayers.V2.Services.Time.CycleSubspanBatchService;
import com.futuredyme.ServiceLayers.V2.Services.Time.CycleSubspanService;
import com.futuredyme.ServiceLayers.V2.Services.Time.TimeSpanBatchService;
import com.futuredyme.ServiceLayers.V2.Services.Time.TimeSpanService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/time/cycleSubspans")
public class CycleSubspanController extends AbstractCrudBatchWithTypeController<CycleSubspan, CycleSubspanDto, Long, TimeSpan, TimeSpanDto> {

    private final CycleSubspanService cycleSubspanService;

    private final CycleSubspanBatchService cycleSubspanBatchService;

    private final TimeSpanService timeSpanService;

    private final TimeSpanBatchService timeSpanBatchService;

    private static final Logger logger = LoggerFactory.getLogger(CycleSubspanController.class);

    public CycleSubspanController(CycleSubspanService cycleSubspanService, CycleSubspanBatchService cycleSubspanBatchService, TimeSpanService timeSpanService, TimeSpanBatchService timeSpanBatchService) {
        this.cycleSubspanService = cycleSubspanService;
        this.cycleSubspanBatchService = cycleSubspanBatchService;
        this.timeSpanService = timeSpanService;
        this.timeSpanBatchService = timeSpanBatchService;
    }

    @Override
    protected BatchWithTypeService<CycleSubspan, CycleSubspanDto, Long, TimeSpan, TimeSpanDto> getBatchingService() {
        return cycleSubspanBatchService;
    }

    @Override
    protected BaseBatchService<TimeSpan, TimeSpanDto, Long> getTypeBatchingService() {
        return timeSpanBatchService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @Override
    protected TypeService<CycleSubspan, TimeSpan, TimeSpanDto> getTypeService() {
        return timeSpanService;
    }

    @Override
    protected BaseWithTypeService<CycleSubspan, CycleSubspanDto, Long, TimeSpan, TimeSpanDto> getBaseWithTypeService() {
        return cycleSubspanService;
    }

    @GetMapping("/cycleSubspansWithJoinsList/{cycleId}")
    public ResponseEntity<List<CycleSubspanWithJoinsListDto>> getCycleSubspanWithJoinsListDtos(@PathVariable Long cycleId) {
        System.out.println(cycleId);
        return processResponseWithDefaultErrorHandling(
                () -> ResponseEntity.ok(cycleSubspanService.getCycleSubspansWithJoinsListDtos(cycleId)),
                getLogger()
        );
    }
}
