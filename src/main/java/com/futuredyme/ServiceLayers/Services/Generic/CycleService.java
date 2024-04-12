package com.futuredyme.ServiceLayers.Services.Generic;

import com.futuredyme.Entities.Time.Cycle;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.ServiceLayers.Repositories.CycleSubspanRepository;
import com.futuredyme.Dto.Generic.Primary.CycleWithCycleSubspanListDto;
import com.futuredyme.Dto.Generic.Secondary.CycleSubspanLeanDto;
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
    public List<CycleSubspanLeanDto> getAllCycleSubspans(Long cycleId) {
        return cycleSubspanRepository.findByParentCycle_Id(cycleId).stream().map(CycleSubspanLeanDto::extract).toList();
    }

    @Transactional
    public CycleWithCycleSubspanListDto getCycleModel(Long cycleId) {
        List<CycleSubspan> byParentCycleId = cycleSubspanRepository.findByParentCycle_Id(cycleId);
        List<CycleSubspanLeanDto> list = byParentCycleId.stream().map(CycleSubspanLeanDto::extract).toList();
        CycleSubspan cycleSubspan = byParentCycleId.get(0);
        Cycle parentCycle = cycleSubspan.getParentCycle();
        return new CycleWithCycleSubspanListDto(
                cycleId,
                list,
                parentCycle.getCycleLengthInDays(),
                parentCycle.getCycleStartDay()
        );
    }
}
