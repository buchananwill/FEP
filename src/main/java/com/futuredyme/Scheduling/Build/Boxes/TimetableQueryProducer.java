package com.futuredyme.Scheduling.Build.Boxes;

import com.futuredyme.Dto.CycleSubspanGroupIndexDto;
import com.futuredyme.Dto.mapping.CycleSubspanGroupViewMapper;
import com.futuredyme.EntityViews.time.*;
import com.futuredyme.Scheduling.Cache.TimetableQuery;
import com.futuredyme.Entities.Time.CycleSubspanJoin;
import com.futuredyme.ServiceLayers.Repositories.CycleSubspanJoinRepository;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.Utils.Maths;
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
        CycleSubspanGroupIndexDto[] groupIndexArray = new CycleSubspanGroupIndexDto[groupIndexList.size()];
        CycleSubspanGroupViewDto[] viewDtoArray = new CycleSubspanGroupViewDto[groupIndexList.size()];
        groupIndexList.stream().map(cycleSubspanGroupIndexMapper::toDto).forEach(cycleSubspanGroupIndexDto -> groupIndexArray[correctToZeroIndexing(cycleSubspanGroupIndexDto.cycleSubspanGroupIndex())] = cycleSubspanGroupIndexDto);
        Set<Long> groupIdSet = groupIndexList.stream().map(CycleSubspanGroupIndex::getCycleSubspanGroupId).collect(Collectors.toSet());
        List<CycleSubspanGroupViewDto> collect = cycleSubspanGroupViewRepository.findById_IdInAndId_JoinOrdinal(groupIdSet, 1).stream().map(cycleSubspanGroupViewMapper::toDto).collect(Collectors.toList());
        Map<Long, CycleSubspanGroupViewDto> longCycleSubspanGroupViewDtoMap = MappingFunctions.mapIdsToEntities(collect);
        for (int i = 0; i < groupIndexArray.length; i++) {
            viewDtoArray[i] = longCycleSubspanGroupViewDtoMap.get(groupIndexArray[i].cycleSubspanGroupId());
        }
        List<CycleSubspanJoin> fromCycleSubspanJoin = cycleSubspanJoinRepository.findAllWithGraph(cycleId);
        Integer maxIndexForCycleId = cycleSubspanIndexRepository.findMaxIndexForCycleId(cycleId);
        return new TimetableQuery(fromCycleSubspanJoin, groupIndexArray, viewDtoArray, Maths.correctToZeroIndexing(maxIndexForCycleId));
    }
}
