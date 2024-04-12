package com.futuredyme.ServiceLayers.V2.Services.Time;

import com.futuredyme.Dto.Generic.Primary.CycleDto;
import com.futuredyme.Entities.Time.Cycle;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import org.springframework.stereotype.Service;

@Service
public class CycleBatchService extends AbstractBatchService<Cycle, CycleDto, Long> {

    private final CycleService cycleService;

    public CycleBatchService(CycleService cycleService) {
        this.cycleService = cycleService;
    }

    @Override
    protected AbstractBaseService<Cycle, CycleDto, Long> getAbstractBaseService() {
        return cycleService;
    }
}
