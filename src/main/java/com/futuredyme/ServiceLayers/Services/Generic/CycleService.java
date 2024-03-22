package com.futuredyme.ServiceLayers.Services.Generic;

import com.futuredyme.Data.Generic.Time.CycleSubspan;
import com.futuredyme.Data.Generic.Time.CycleSubspanRepository;
import com.futuredyme.ServiceLayers.Dto.Workshop.CycleSubspanDto;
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
}
