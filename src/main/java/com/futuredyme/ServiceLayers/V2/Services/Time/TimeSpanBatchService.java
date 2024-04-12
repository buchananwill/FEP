package com.futuredyme.ServiceLayers.V2.Services.Time;

import com.futuredyme.Dto.Generic.Secondary.TimeSpanDto;
import com.futuredyme.Entities.Time.TimeSpan;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import org.springframework.stereotype.Service;

@Service
public class TimeSpanBatchService extends AbstractBatchService<TimeSpan, TimeSpanDto, Long> {

    private final TimeSpanService timeSpanService;

    public TimeSpanBatchService(TimeSpanService timeSpanService) {
        this.timeSpanService = timeSpanService;
    }

    @Override
    protected AbstractBaseService<TimeSpan, TimeSpanDto, Long> getAbstractBaseService() {
        return timeSpanService;
    }
}
