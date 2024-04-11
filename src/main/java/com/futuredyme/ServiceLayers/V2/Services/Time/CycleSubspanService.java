package com.futuredyme.ServiceLayers.V2.Services.Time;

import com.futuredyme.Dto.Generic.Secondary.CycleSubspanDto;
import com.futuredyme.Dto.Generic.Secondary.TimeSpanDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.TimeSpan;
import com.futuredyme.ServiceLayers.Repositories.CycleSubspanRepository;
import com.futuredyme.ServiceLayers.V2.Interfaces.TypeService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseWithTypeService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.function.BiFunction;
import java.util.function.Function;

public class CycleSubspanService extends AbstractBaseWithTypeService<
        CycleSubspan,
        CycleSubspanDto,
        Long,
        TimeSpan,
        TimeSpanDto> {

    private final CycleSubspanRepository cycleSubspanRepository;

    public CycleSubspanService(CycleSubspanRepository cycleSubspanRepository) {
        this.cycleSubspanRepository = cycleSubspanRepository;
    }

    @Override
    protected PatchFromDto<CycleSubspan, CycleSubspanDto> getPuttingFunction() {
        return null;
    }

    @Override
    protected JpaRepository<CycleSubspan, Long> getRepository() {
        return cycleSubspanRepository;
    }

    @Override
    protected JpaSpecificationExecutor<CycleSubspan> getSpecificationExecutor() {
        return cycleSubspanRepository;
    }

    @Override
    protected TypeService<CycleSubspan, TimeSpan, TimeSpanDto> getTypeService() {
        return null;
    }

    @Override
    protected BiFunction<TimeSpan, CycleSubspanDto, CycleSubspan> getCreateEntityWithTypeAndDtoFunction() {
        return null;
    }

    @Override
    protected Function<CycleSubspanDto, TimeSpanDto> getTypeDtoFromDtoExtractor() {
        return null;
    }

    @Override
    protected PatchFromDto<CycleSubspan, CycleSubspanDto> getPatchWithoutType() {
        return (cycleSubspan, cycleSubspanDto) -> cycleSubspan;
    }
}
