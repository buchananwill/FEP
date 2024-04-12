package com.futuredyme.ServiceLayers.V2.Controllers.Time;

import com.futuredyme.Entities.Time.Cycle;
import com.futuredyme.Entities.Time.CycleDto;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudController;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseService;
import com.futuredyme.ServiceLayers.V2.Services.Time.CycleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/time/cycles")
public class CycleController extends AbstractCrudController<Cycle, CycleDto, Long> {

    private final CycleService cycleService;

    private static final Logger logger = LoggerFactory.getLogger(CycleController.class);

    public CycleController(CycleService cycleService) {
        this.cycleService = cycleService;
    }

    @Override
    protected BaseService<Cycle, CycleDto, Long> getBaseService() {
        return cycleService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }
}
