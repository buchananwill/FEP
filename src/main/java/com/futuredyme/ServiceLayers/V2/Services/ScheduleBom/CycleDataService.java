package com.futuredyme.ServiceLayers.V2.Services.ScheduleBom;

import com.futuredyme.Dto.Time.SpecialRead.CycleSubspanGroupIndexDto;
import com.futuredyme.Dto.ScheduleBom.CycleData;
import com.futuredyme.EntityViews.time.CycleSubspanGroupIndex;
import com.futuredyme.EntityViews.time.CycleSubspanGroupIndexRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CycleDataService {

    private final CycleSubspanGroupIndexRepository cycleSubspanGroupIndexRepository;

    public CycleDataService(CycleSubspanGroupIndexRepository cycleSubspanGroupIndexRepository) {
        this.cycleSubspanGroupIndexRepository = cycleSubspanGroupIndexRepository;
    }

    public CycleData getCycleData(Long cycleId) {
        List<CycleSubspanGroupIndex> groupIndexList = cycleSubspanGroupIndexRepository.findByCycleId(cycleId);

        CycleSubspanGroupIndexDto[] groupIndexArray = new CycleSubspanGroupIndexDto[groupIndexList.size()];

        List<CycleSubspanGroupIndexDto> cycleSubspanGroupIndexDtos = groupIndexList.stream().map(CycleSubspanGroupIndex::convertToDto).toList();
        for (int i = 0; i < groupIndexArray.length; i++) {
            CycleSubspanGroupIndexDto cycleSubspanGroupIndex = cycleSubspanGroupIndexDtos.get(i);
            groupIndexArray[i] = cycleSubspanGroupIndex;
        }

        return new CycleData(groupIndexArray);

    }


}
