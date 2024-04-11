package com.futuredyme.ServiceLayers.Services.Generic;

import com.futuredyme.Entities.Time.Cycle;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.ServiceLayers.Repositories.CycleSubspanRepository;
import com.futuredyme.Dto.Generic.Primary.CycleDto;
import com.futuredyme.Dto.Generic.Secondary.CycleSubspanDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CycleService {

    private final CycleSubspanRepository cycleSubspanRepository;

    public CycleService(CycleSubspanRepository cycleSubspanRepository) {
        this.cycleSubspanRepository = cycleSubspanRepository;
    }

    @Transactional
    public List<CycleSubspanDto> getAllCycleSubspans(Long cycleId) {
        return cycleSubspanRepository.findByParentCycle_Id(cycleId).stream().map(CycleSubspanDto::extract).toList();
    }

    @Transactional
    public CycleDto getCycleModel(Long cycleId) {
        List<CycleSubspan> byParentCycleId = cycleSubspanRepository.findByParentCycle_Id(cycleId);
        List<CycleSubspanDto> list = byParentCycleId.stream().map(CycleSubspanDto::extract).toList();
        CycleSubspan cycleSubspan = byParentCycleId.get(0);
        Cycle parentCycle = cycleSubspan.getParentCycle();
        return new CycleDto(
                cycleId,
                list,
                parentCycle.getCycleLengthInDays(),
                parentCycle.getCycleStartDay()
        );
    }
}
