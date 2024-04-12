package com.futuredyme.ServiceLayers.V2.Services.Time;

import com.futuredyme.Entities.Time.TimeDivision;
import com.futuredyme.Dto.Generic.Primary.TimeDivisionDto;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import org.springframework.stereotype.Service;

@Service
public class TimeDivisionBatchService extends AbstractBatchService<TimeDivision, TimeDivisionDto, Long> {

    private final TimeDivisionService timeDivisionService;

    public TimeDivisionBatchService(TimeDivisionService timeDivisionService) {
        this.timeDivisionService = timeDivisionService;
    }

    @Override
    protected AbstractBaseService<TimeDivision, TimeDivisionDto, Long> getAbstractBaseService() {
        return timeDivisionService;
    }
}
