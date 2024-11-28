package com.futuredyme.Scheduling.Build.Boxes;

import com.futuredyme.Dto.CycleSubspanGroupIndexDto;
import com.futuredyme.Dto.mapping.CycleSubspanGroupViewMapper;
import com.futuredyme.EntityViews.time.*;
import com.futuredyme.Scheduling.Cache.TimetableQuery;
import com.futuredyme.ServiceLayers.Repositories.CycleSubspanJoinRepository;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.futuredyme.Utils.Maths.correctToZeroIndexing;

/**
 * Given the ID of a Cycle, returns a TimetableQuery for that Cycle
 * */
@Component
public class TimetableQueryProducer implements Function<Long, TimetableQuery> {

    private final CycleSubspanJoinRepository cycleSubspanJoinRepository;
    private final CycleSubspanGroupIndexRepository cycleSubspanGroupIndexRepository;
    private final CycleSubspanGroupIndexMapper cycleSubspanGroupIndexMapper;
    private final CycleSubspanGroupViewRepository cycleSubspanGroupViewRepository;
    private final CycleSubspanGroupViewMapper cycleSubspanGroupViewMapper;
    private final CycleSubspanIndexRepository cycleSubspanIndexRepository;

    public TimetableQueryProducer(CycleSubspanJoinRepository cycleSubspanJoinRepository,
                                  CycleSubspanGroupIndexRepository cycleSubspanGroupIndexRepository,
                                  CycleSubspanGroupIndexMapper cycleSubspanGroupIndexMapper, CycleSubspanGroupViewRepository cycleSubspanGroupViewRepository,
                                  CycleSubspanGroupViewMapper cycleSubspanGroupViewMapper, CycleSubspanIndexRepository cycleSubspanIndexRepository) {
        this.cycleSubspanJoinRepository = cycleSubspanJoinRepository;
        this.cycleSubspanGroupIndexRepository = cycleSubspanGroupIndexRepository;
        this.cycleSubspanGroupIndexMapper = cycleSubspanGroupIndexMapper;
        this.cycleSubspanGroupViewRepository = cycleSubspanGroupViewRepository;
        this.cycleSubspanGroupViewMapper = cycleSubspanGroupViewMapper;
        this.cycleSubspanIndexRepository = cycleSubspanIndexRepository;
    }

    @Override
    public TimetableQuery apply(Long cycleId) {
        List<CycleSubspanGroupIndex> groupIndexList = cycleSubspanGroupIndexRepository.findByCycleId(cycleId);
        Set<Long> groupIdSet = groupIndexList.stream().map(CycleSubspanGroupIndex::getCycleSubspanGroupId).collect(Collectors.toSet());
        List<CycleSubspanGroupViewDto> collect = cycleSubspanGroupViewRepository.findById_IdInAndId_JoinOrdinal(groupIdSet, 1).stream().map(cycleSubspanGroupViewMapper::toDto).collect(Collectors.toList());
        Map<Long, CycleSubspanGroupViewDto> longCycleSubspanGroupViewDtoMap = MappingFunctions.mapIdsToEntities(collect);
        // TODO Schedule_BOM
        CycleSubspanGroupIndexDto[] groupIndexArray = new CycleSubspanGroupIndexDto[groupIndexList.size()];
        // TODO Schedule_BOM
        CycleSubspanGroupViewDto[] viewDtoArray = new CycleSubspanGroupViewDto[groupIndexList.size()];
        List<CycleSubspanGroupIndexDto> cycleSubspanGroupIndexDtos = groupIndexList.stream().map(cycleSubspanGroupIndexMapper::toDto).toList();
        for (int i = 0; i < groupIndexArray.length; i++) {
            CycleSubspanGroupIndexDto cycleSubspanGroupIndex = cycleSubspanGroupIndexDtos.get(i);
            groupIndexArray[i] = cycleSubspanGroupIndex;
            viewDtoArray[i] = longCycleSubspanGroupViewDtoMap.get(cycleSubspanGroupIndex.cycleSubspanGroupId());
        }

        return new TimetableQuery(groupIndexArray, viewDtoArray);
    }
}
