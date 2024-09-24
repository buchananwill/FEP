package com.futuredyme.ServiceLayers.V2.Services.Time;

import com.futuredyme.Dto.Generic.Primary.CycleSubspanGroupDto;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import org.springframework.stereotype.Service;

@Service
public class CycleSubspanGroupBatchService extends AbstractBatchService<CycleSubspanGroup, CycleSubspanGroupDto, Long> {
    private final CycleSubspanGroupService cycleSubspanGroupService;

    public CycleSubspanGroupBatchService(CycleSubspanGroupService cycleSubspanGroupService) {
        super();
        this.cycleSubspanGroupService = cycleSubspanGroupService;
    }

    @Override
    protected AbstractBaseService<CycleSubspanGroup, CycleSubspanGroupDto, Long> getAbstractBaseService() {
        return cycleSubspanGroupService;
    }
}
