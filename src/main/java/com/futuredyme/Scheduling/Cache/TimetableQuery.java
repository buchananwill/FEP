package com.futuredyme.Scheduling.Cache;

import com.futuredyme.Dto.Time.SpecialRead.CycleSubspanGroupIndexDto;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class TimetableQuery implements TimetableQueryInterface {

    private final List<Integer> periodSeedList = new ArrayList<>();

    private final CycleSubspanGroupIndexDto[] cycleSubspanGroupIndexDtos;
    private final int maxCycleSubspanIndexZeroIndexed;
    private final Map<Long, CycleSubspanGroupIndexDto> idToGroupIndexMap = new HashMap<>();
    private final Map<Integer, Map<Integer, List<CycleSubspanGroupIndexDto>>> cacheOfSmallerCycleSubspanGroups = new HashMap<>();
    private final AtomicInteger seed = new AtomicInteger();

    public TimetableQuery(CycleSubspanGroupIndexDto[] cycleSubspanGroupIndexDtos) {

        this.cycleSubspanGroupIndexDtos = cycleSubspanGroupIndexDtos;

        this.maxCycleSubspanIndexZeroIndexed = Arrays.stream(cycleSubspanGroupIndexDtos).mapToInt(c -> c.getCycleSubspanIndexIntSetZeroIndexed().stream().mapToInt(Integer::intValue).max().orElse(0)).max().orElse(0);



        computeCachedData();
    }

    private void computeCachedData() {
        for (int i = 0; i < cycleSubspanGroupIndexDtos.length; i++) {
            CycleSubspanGroupIndexDto cycleSubspanGroupIndexDto = cycleSubspanGroupIndexDtos[i];
            idToGroupIndexMap.put(cycleSubspanGroupIndexDto.cycleSubspanGroupId(), cycleSubspanGroupIndexDto);
        }
        cacheSeedSequence();
    }

    /**
     * TODO: make this a seed-able random input
     * */
    private void cacheSeedSequence() {
        Set<Integer> unsequencedPeriods = Arrays.stream(cycleSubspanGroupIndexDtos).map(CycleSubspanGroupIndexDto::getCycleSubspanIndexIntSetZeroIndexed).flatMap(Collection::stream).collect(Collectors.toSet());
        ArrayList<Integer> integers = new ArrayList<>(unsequencedPeriods);
        Collections.shuffle(integers);
        periodSeedList.addAll(integers);
    }

    @Override
    public Integer getNextIdealCycleSubspan() {
        int nextSeed = seed.incrementAndGet();
        if (nextSeed >= periodSeedList.size()) {
            nextSeed = nextSeed % periodSeedList.size();
        }

        return periodSeedList.get(nextSeed);

    }

    @Override
    public double getPhaseDifference(int cycleSubspanIndex, Integer cycleSubspanIndex2) {
        if (cycleSubspanIndex2 == null)
            throw new IllegalArgumentException("Cannot check null periods.");

        double period1Phase = (double) (cycleSubspanIndex+1) / (maxCycleSubspanIndexZeroIndexed+1);
        double period2Phase = (double) (cycleSubspanIndex2+1) / (maxCycleSubspanIndexZeroIndexed+1);
        return Math.min(Math.abs(period1Phase - period2Phase), Math.abs(period2Phase - period1Phase));
    }

    @Override
    public CycleSubspanGroupIndexDto getCycleSubspanGroupIndexDto(Long cycleSubspanGroupId) {
        return idToGroupIndexMap.get(cycleSubspanGroupId);
    }

    @Override
    public Map<Integer, List<CycleSubspanGroupIndexDto>> getCacheOfSmallerCycleSubspanGroups(Integer cycleSubspanGroupIndex) {
        return cacheOfSmallerCycleSubspanGroups.computeIfAbsent(cycleSubspanGroupIndex,
                k -> cycleSubspanGroupIndexDtos[cycleSubspanGroupIndex].getCycleSubspanGroupSubsetIdList().stream().map(idToGroupIndexMap::get).collect(Collectors.groupingBy(CycleSubspanGroupIndexDto::size)));
    }

    @Override
    public CycleSubspanGroupIndexDto[] getAllCycleSubspanGroupIndexDtos() {
        return cycleSubspanGroupIndexDtos;
    }

    @Override
    public int getCycleSubspanGroupIndexCount() {
        return getAllCycleSubspanGroupIndexDtos().length;
    }

    @Override
    public CycleSubspanGroupIndexDto getCycleSubspanGroupIndexDto(int index) {
        return cycleSubspanGroupIndexDtos[index];
    }

}
