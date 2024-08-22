package com.futuredyme.ServiceLayers.V2.Controllers.Time;

import com.futuredyme.Dto.Generic.Primary.CycleInitDto;
import com.futuredyme.Entities.Time.Cycle;
import com.futuredyme.Dto.Generic.Primary.CycleDto;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudBatchController;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseBatchService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseService;
import com.futuredyme.ServiceLayers.V2.Services.Time.CycleBatchService;
import com.futuredyme.ServiceLayers.V2.Services.Time.CycleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/time/cycles")
public class CycleController extends AbstractCrudBatchController<Cycle, CycleDto, Long> {

    private final CycleService cycleService;

    private final CycleBatchService cycleBatchService;

    private static final Logger logger = LoggerFactory.getLogger(CycleController.class);

    public CycleController(CycleService cycleService, CycleBatchService cycleBatchService) {
        this.cycleService = cycleService;
        this.cycleBatchService = cycleBatchService;
    }

    @Override
    protected BaseService<Cycle, CycleDto, Long> getBaseService() {
        return cycleService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }

    @Override
    protected BaseBatchService<Cycle, CycleDto, Long> getBatchingService() {
        return cycleBatchService;
    }

    @PostMapping("/createFromInitDto")
    public ResponseEntity<CycleDto> createFromInitDto(@RequestBody CycleInitDto initDto) {
        return processResponseWithDefaultErrorHandling(
                () -> ResponseEntity.ok(cycleService.createFromInitDto(initDto)),
                getLogger()
        );
    }
}
