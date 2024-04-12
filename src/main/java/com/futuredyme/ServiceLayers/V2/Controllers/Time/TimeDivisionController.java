package com.futuredyme.ServiceLayers.V2.Controllers.Time;

import com.futuredyme.Entities.Time.TimeDivision;
import com.futuredyme.Dto.Generic.Primary.TimeDivisionDto;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudBatchController;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseBatchService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseService;
import com.futuredyme.ServiceLayers.V2.Services.Time.TimeDivisionBatchService;
import com.futuredyme.ServiceLayers.V2.Services.Time.TimeDivisionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/time/timeDivisions")
public class TimeDivisionController extends AbstractCrudBatchController<TimeDivision, TimeDivisionDto, Long> {

    private final TimeDivisionService timeDivisionService;

    private final TimeDivisionBatchService timeDivisionBatchService;

    private static final Logger logger = LoggerFactory.getLogger(TimeDivisionController.class);

    public TimeDivisionController(TimeDivisionService timeDivisionService, TimeDivisionBatchService timeDivisionBatchService) {
        this.timeDivisionService = timeDivisionService;
        this.timeDivisionBatchService = timeDivisionBatchService;
    }

    @Override
    protected BaseBatchService<TimeDivision, TimeDivisionDto, Long> getBatchingService() {
        return timeDivisionBatchService;
    }

    @Override
    protected BaseService<TimeDivision, TimeDivisionDto, Long> getBaseService() {
        return timeDivisionService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }
}
