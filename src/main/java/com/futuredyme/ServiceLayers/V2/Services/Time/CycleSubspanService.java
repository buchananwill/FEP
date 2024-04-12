package com.futuredyme.ServiceLayers.V2.Services.Time;

import com.futuredyme.Dto.Generic.Secondary.TimeSpanDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Time.Cycle;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanDto;
import com.futuredyme.Entities.Time.TimeSpan;
import com.futuredyme.ServiceLayers.Repositories.CycleRepository;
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

    private final CycleRepository cycleRepository;

    public CycleSubspanService(CycleSubspanRepository cycleSubspanRepository, CycleRepository cycleRepository) {
        this.cycleSubspanRepository = cycleSubspanRepository;
        this.cycleRepository = cycleRepository;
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
    protected Function<CycleSubspanDto, TimeSpanDto> getTypeDtoFromDtoExtractor() {
        return CycleSubspanDto::getTimeSpan;
    }

    @Override
    protected PatchFromDto<CycleSubspan, CycleSubspanDto> getPuttingFunction() {
        return  ((cycleSubspan, cycleSubspanDto) -> {
            cycleSubspan.setDescription(cycleSubspanDto.getDescription());
            return cycleSubspan;
        });
    }

    @Override
    protected BiFunction<TimeSpan, CycleSubspanDto, CycleSubspan> getCreateEntityWithTypeAndDtoFunction() {
        return (timeSpan, cycleSubspanDto) -> {
            Cycle cycle = cycleRepository.findById(cycleSubspanDto.getParentCycleId()).orElseThrow();
            return new CycleSubspan(
                    timeSpan,
                    cycleSubspanDto.getZeroIndexedCycleDay(),
                    cycleSubspanDto.getDescription(),
                    cycle
            );
        };
    }

    @Override
    protected PatchFromDto<CycleSubspan, CycleSubspanDto> getPatchWithoutType() {
        return (cycleSubspan, cycleSubspanDto) -> {
            cycleSubspan.setDescription(cycleSubspanDto.getDescription());
            return cycleSubspan;
        };
    }
}
