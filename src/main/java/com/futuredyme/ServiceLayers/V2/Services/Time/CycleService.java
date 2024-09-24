package com.futuredyme.ServiceLayers.V2.Services.Time;

import com.futuredyme.Dto.Generic.Primary.CycleInitDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Time.Cycle;
import com.futuredyme.Dto.Generic.Primary.CycleDto;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Sandbox.CycleModelGenerator;
import com.futuredyme.ServiceLayers.Repositories.CycleRepository;
import com.futuredyme.ServiceLayers.Repositories.CycleSubspanGroupRepository;
import com.futuredyme.ServiceLayers.Repositories.CycleSubspanRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.function.Function;


@Service
public class CycleService extends AbstractBaseService<Cycle, CycleDto, Long> {

    private final CycleRepository cycleRepository;

    private final CycleSubspanGroupRepository cycleSubspanGroupRepository;
    private final TimeSpanService timeSpanService;
    private final CycleSubspanRepository cycleSubspanRepository;

    public CycleService(CycleRepository cycleRepository, CycleSubspanGroupRepository cycleSubspanGroupRepository, TimeSpanService timeSpanService, CycleSubspanRepository cycleSubspanRepository) {
        this.cycleRepository = cycleRepository;
        this.cycleSubspanGroupRepository = cycleSubspanGroupRepository;
        this.timeSpanService = timeSpanService;
        this.cycleSubspanRepository = cycleSubspanRepository;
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

    @Transactional
    public CycleDto createFromInitDto(CycleInitDto initDto) {
        CycleModelGenerator cycleModelGenerator = new CycleModelGenerator(initDto, cycleRepository, timeSpanService, cycleSubspanGroupRepository, cycleSubspanRepository);
        Cycle cycle = cycleModelGenerator.getCycle();
        HashSet<CycleSubspanGroup> cycleSubspanGroups = new HashSet<>(cycle.getValidCycleSubspanGroups());
//        cycleSubspanGroupRepository.saveAllAndFlush(cycleSubspanGroups);
        return cycle.convertToDto();
    }
}
