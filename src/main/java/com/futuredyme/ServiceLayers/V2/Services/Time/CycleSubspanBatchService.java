package com.futuredyme.ServiceLayers.V2.Services.Time;

import com.futuredyme.Dto.Generic.Tertiary.TimeSpanDto;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Dto.Generic.Tertiary.CycleSubspanDto;
import com.futuredyme.Entities.Time.TimeSpan;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseWithTypeService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchWithTypeService;
import org.springframework.stereotype.Service;

import java.util.function.BiConsumer;
import java.util.function.Function;

@Service
public class CycleSubspanBatchService extends AbstractBatchWithTypeService<CycleSubspan, CycleSubspanDto, Long, TimeSpan, TimeSpanDto> {

    private final CycleSubspanService cycleSubspanService;

    private final TimeSpanBatchService timeSpanBatchService;

    public CycleSubspanBatchService(CycleSubspanService cycleSubspanService, TimeSpanBatchService timeSpanBatchService) {
        this.cycleSubspanService = cycleSubspanService;
        this.timeSpanBatchService = timeSpanBatchService;
    }

    @Override
    protected AbstractBaseWithTypeService<CycleSubspan, CycleSubspanDto, Long, TimeSpan, TimeSpanDto> getBaseWithTypeService() {
        return cycleSubspanService;
    }

    @Override
    protected AbstractBatchService<TimeSpan, TimeSpanDto, Long> getBatchServiceForType() {
        return timeSpanBatchService;
    }

    @Override
    protected Function<CycleSubspanDto, TimeSpanDto> getTypeDtoAccessor() {
        return CycleSubspanDto::getTimeSpanDto;
    }

    @Override
    protected BiConsumer<CycleSubspan, TimeSpan> getEntityTypeSetter() {
        return CycleSubspan::setTimeSpan;
    }
}
