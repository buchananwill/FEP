package com.futuredyme.Scheduling.Cache;

import com.futuredyme.Dto.CycleSubspanGroupIndexDto;
import com.futuredyme.EntityViews.time.CycleSubspanGroupViewDto;
import com.futuredyme.Utils.Maths;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

public class TimetableQuery {

    private final List<Integer> periodSeedList = new ArrayList<>();

    private final CycleSubspanGroupIndexDto[] cycleSubspanGroupIndexDtos;
    private final CycleSubspanGroupViewDto[] cycleSubspanGroupViewDtos;
    private final int maxCycleSubspanIndexZeroIndexed;
    private final Map<Long, CycleSubspanGroupIndexDto> idToGroupIndexMap = new HashMap<>();
    private final Map<Integer, Map<Integer, List<CycleSubspanGroupIndexDto>>> cacheOfSmallerCycleSubspanGroups = new HashMap<>();
    private final AtomicInteger seed = new AtomicInteger();

    public TimetableQuery(CycleSubspanGroupIndexDto[] cycleSubspanGroupIndexDtos, CycleSubspanGroupViewDto[] cycleSubspanGroupViewDtos) {

        this.cycleSubspanGroupIndexDtos = cycleSubspanGroupIndexDtos;
        this.cycleSubspanGroupViewDtos = cycleSubspanGroupViewDtos;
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

    public Integer getNextIdealPeriod() {
        int nextSeed = seed.incrementAndGet();
        if (nextSeed >= periodSeedList.size()) {
            nextSeed = nextSeed % periodSeedList.size();
        }

        return periodSeedList.get(nextSeed);

    }

    public double getPhaseDifference(int period1ZeroIndexed, Integer period2ZeroIndexed) {
        if (period2ZeroIndexed == null)
            throw new IllegalArgumentException("Cannot check null periods.");

        double period1Phase = (double) (period1ZeroIndexed+1) / (maxCycleSubspanIndexZeroIndexed+1);
        double period2Phase = (double) (period2ZeroIndexed+1) / (maxCycleSubspanIndexZeroIndexed+1);
        return Math.min(Math.abs(period1Phase - period2Phase), Math.abs(period2Phase - period1Phase));
    }

    public CycleSubspanGroupIndexDto getCycleSubspanGroupIndexDto(Long cycleSubspanGroupId) {
        return idToGroupIndexMap.get(cycleSubspanGroupId);
    }

    public Map<Integer, List<CycleSubspanGroupIndexDto>> getCacheOfSmallerCycleSubspanGroups(Integer cycleSubspanGroupIndex) {
        return cacheOfSmallerCycleSubspanGroups.computeIfAbsent(cycleSubspanGroupIndex,
                k -> cycleSubspanGroupIndexDtos[cycleSubspanGroupIndex].getCycleSubspanGroupSubsetIdList().stream().map(idToGroupIndexMap::get).collect(Collectors.groupingBy(CycleSubspanGroupIndexDto::size)));
    }

    public CycleSubspanGroupIndexDto[] getAllCycleSubspanGroupIndexDtos() {
        return cycleSubspanGroupIndexDtos;
    }

    public CycleSubspanGroupViewDto getCycleSubspanGroupView(CycleSubspanGroupIndexDto cycleSubspanGroupIndexDto) {
        return cycleSubspanGroupViewDtos[cycleSubspanGroupIndexDto.getZeroIndexed()];
    }
}
