package com.futuredyme.ServiceLayers.V2.Services.Time;

import com.futuredyme.Dto.Time.Creation.CycleSubspanDefinitionDto;
import com.futuredyme.Dto.Time.Canonical.CycleDto;
import com.futuredyme.Dto.Time.Creation.CycleInitDto;
import com.futuredyme.Dto.Time.Creation.CycleInitWithCycleSubspanDefinitions;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Time.*;
import com.futuredyme.Sandbox.CycleModelGenerator;
import com.futuredyme.ServiceLayers.Repositories.CycleRepository;
import com.futuredyme.ServiceLayers.Repositories.CycleSubspanGroupRepository;
import com.futuredyme.ServiceLayers.Repositories.CycleSubspanRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalTime;
import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;


@Service
public class CycleService extends AbstractBaseService<Cycle, CycleDto> {

    private final CycleRepository cycleRepository;

    private final CycleSubspanGroupRepository cycleSubspanGroupRepository;
    private final TimeSpanService timeSpanService;
    private final CycleSubspanRepository cycleSubspanRepository;
    private final TimeDivisionBatchService timeDivisionBatchService;
    private final TimeDivisionService timeDivisionService;

    public CycleService(CycleRepository cycleRepository, CycleSubspanGroupRepository cycleSubspanGroupRepository, TimeSpanService timeSpanService, CycleSubspanRepository cycleSubspanRepository, TimeDivisionBatchService timeDivisionBatchService, TimeDivisionService timeDivisionService) {
        this.cycleRepository = cycleRepository;
        this.cycleSubspanGroupRepository = cycleSubspanGroupRepository;
        this.timeSpanService = timeSpanService;
        this.cycleSubspanRepository = cycleSubspanRepository;
        this.timeDivisionBatchService = timeDivisionBatchService;
        this.timeDivisionService = timeDivisionService;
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

    @Transactional
    public CycleDto createFromCycleSubspanDefinitions(CycleInitWithCycleSubspanDefinitions cycleInitDto) {
        int maxZeroIndexedCycleDay = cycleInitDto.cycleSubspanDefinitions().stream().mapToInt(CycleSubspanDefinitionDto::zeroIndexedCycleDay).max().orElse(0);
        int ceil = (int) Math.ceil((double) maxZeroIndexedCycleDay / 7);
        Cycle cycle = cycleRepository.save(new Cycle(ceil, cycleInitDto.cycleDayZero()));
        List<CycleSubspanDefinitionDto> safeSortedDefinitionList = cycleInitDto.cycleSubspanDefinitions().stream().sorted(Comparator.comparing(CycleSubspanDefinitionDto::zeroIndexedCycleDay).thenComparing(CycleSubspanDefinitionDto::startTime)).toList();
        Set<LocalTime> collect = safeSortedDefinitionList.stream()
                .map(dto -> List.of(dto.startTime(), dto.endTime()))
                .flatMap(Collection::stream)
                .collect(Collectors.toSet());
        Map<LocalTime, TimeDivision> localTimeTimeDivisionMap = timeDivisionService.findOrCreate(collect);
        Map<LocalTime, List<TimeSpan>> byStartTimeDivision = timeSpanService.findByStartTimeDivision(localTimeTimeDivisionMap.values());
        Set<TimeSpan> timeSpansToSave = safeSortedDefinitionList.stream().filter(cycleSubspanDefinitionDto -> {
                    return !byStartTimeDivision.containsKey(cycleSubspanDefinitionDto.startTime()) ||
                            byStartTimeDivision.get(cycleSubspanDefinitionDto.startTime()).stream().noneMatch(ts -> ts.getEndTime().equals(cycleSubspanDefinitionDto.endTime()));
                }).map(csdef -> new TimeSpan(localTimeTimeDivisionMap.get(csdef.startTime()), localTimeTimeDivisionMap.get(csdef.endTime()), csdef.name()))
                .collect(Collectors.toSet());
        List<TimeSpan> timeSpans = timeSpanService.getRepository().saveAllAndFlush(timeSpansToSave);
        Map<LocalTime, Map<LocalTime, TimeSpan>> localTimeListHashMap = new HashMap<>();
        ArrayList<TimeSpan> timeSpans1 = new ArrayList<>(timeSpans);
        timeSpans1.addAll(byStartTimeDivision.values().stream().flatMap(Collection::stream).toList());
        timeSpans1.forEach(ts -> localTimeListHashMap.computeIfAbsent(ts.getStartTime(), k -> new HashMap<>()).put(ts.getEndTime(), ts));
        BiFunction<LocalTime, LocalTime, TimeSpan> timespanFinder = (start, end) -> {
            return localTimeListHashMap.get(start).get(end);
        };
        List<CycleSubspan> cycleSubspanList = safeSortedDefinitionList.stream().map(csdef -> cycle.createCycleSubspan(timespanFinder.apply(csdef.startTime(), csdef.endTime()), csdef.zeroIndexedCycleDay(), csdef.name())).toList();
        cycleSubspanRepository.saveAllAndFlush(cycleSubspanList);
        List<CycleSubspanGroup> cycleSubspanGroups = new ArrayList<>();
        List<List<CycleSubspan>> cycleSubspanItemLists = new ArrayList<>();
        for (int i = 0; i < safeSortedDefinitionList.size(); i++) {
            CycleSubspanDefinitionDto cycleSubspanDefinitionDto = safeSortedDefinitionList.get(i);
            int finalI = i;
            cycleSubspanDefinitionDto.getBeginsGroupsOfSizeIntList().forEach(groupSize -> {
                List<CycleSubspan> cycleSubspans = new ArrayList<>();
                for (int groupIndex = 0; groupIndex < groupSize; groupIndex++) {
                    cycleSubspans.add(cycleSubspanList.get(finalI + groupIndex));
                }
                if (!cycleSubspans.isEmpty()) {
                    cycleSubspanGroups.add(new CycleSubspanGroup());
                    cycleSubspanItemLists.add(cycleSubspans);
                }
            });
        }
        cycleSubspanGroupRepository.saveAllAndFlush(cycleSubspanGroups);
        for (int i = 0; i < cycleSubspanGroups.size(); i++) {
            CycleSubspanGroup cycleSubspanGroup = cycleSubspanGroups.get(i);
            List<CycleSubspan> cycleSubspans = cycleSubspanItemLists.get(i);
            cycleSubspans.forEach(cycleSubspanGroup::addItem);
        }
        return cycle.convertToDto();

    }
}
