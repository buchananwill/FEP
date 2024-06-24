package com.futuredyme.ServiceLayers.V2.Services.Time;

import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Time.Cycle;
import com.futuredyme.Dto.Generic.Primary.CycleDto;
import com.futuredyme.ServiceLayers.Repositories.CycleRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.function.Function;


@Service
public class CycleService extends AbstractBaseService<Cycle, CycleDto, Long> {

    private final CycleRepository cycleRepository;

    public CycleService(CycleRepository cycleRepository) {
        this.cycleRepository = cycleRepository;
    }

    @Override
    protected Function<CycleDto, Cycle> getEntityCreationFunction() {
        return cycleDto -> new Cycle(cycleDto.getCycleLengthInWeeks(), cycleDto.getCycleDayZero());
    }

    @Override
    protected PatchFromDto<Cycle, CycleDto> getPatchingFunction() {
        return (cycle, cycleDto) -> {
            cycle.setCycleLengthInWeeks(cycleDto.getCycleLengthInWeeks());
            cycle.setCycleStartDay(cycleDto.getCycleDayZero());
            return cycle;
        };
    }

    @Override
    protected JpaRepository<Cycle, Long> getRepository() {
        return cycleRepository;
    }

    @Override
    protected JpaSpecificationExecutor<Cycle> getSpecificationExecutor() {
        return cycleRepository;
    }
}
