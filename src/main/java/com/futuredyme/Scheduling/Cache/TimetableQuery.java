package com.futuredyme.Scheduling.Cache;

import com.futuredyme.Dto.CycleSubspanGroupIndexDto;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanJoin;
import com.futuredyme.EntityViews.time.CycleSubspanGroupViewDto;
import com.futuredyme.Utils.CartesianProduct;
import com.futuredyme.Utils.Maths;

import java.time.DayOfWeek;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class TimetableQuery {

    public static final int SECONDS_IN_A_DAY = 86400;
    private static final int DAYS_IN_A_WEEK = 7;

    private final Set<CycleSubspanGroup> cycleSubspanGroups;

    private final Set<CycleSubspanJoin> cycleSubspanJoinSet;

    private final long cycleLengthInSeconds;

    private final Set<CycleSubspan> cycleSubspans;

    private final Map<CycleSubspan, Map<CycleSubspan, Double>> absPhaseDifferenceCache = new HashMap<>();
    private final List<Integer> periodSeedList = new ArrayList<>();
    private final CycleModel cycle;

    private final CycleSubspanGroupIndexDto[] cycleSubspanGroupIndexDtos;
    private final CycleSubspanGroupViewDto[] cycleSubspanGroupViewDtos;
    private final int maxCycleSubspanIndexZeroIndexed;
    private final Map<Long, CycleSubspanGroupIndexDto> idToGroupIndexMap = new HashMap<>();
    private final Map<Integer, Map<Integer, List<CycleSubspanGroupIndexDto>>> cacheOfSmallerCycleSubspanGroups = new HashMap<>();
    private final AtomicInteger seed = new AtomicInteger();

    public TimetableQuery(List<CycleSubspanJoin> cycleSubspanJoinList, CycleSubspanGroupIndexDto[] cycleSubspanGroupIndexDtos, CycleSubspanGroupViewDto[] cycleSubspanGroupViewDtos, int maxCycleSubspanIndexZeroIndexed) {
        this.cycleSubspanJoinSet = Collections.unmodifiableSet(new HashSet<>(cycleSubspanJoinList));
        this.cycleSubspanGroups = cycleSubspanJoinList.stream().map(CycleSubspanJoin::getCycleSubspanGroup).collect(Collectors.toSet());
        this.cycleSubspans = cycleSubspanJoinList.stream().map(CycleSubspanJoin::getCycleSubspan).collect(Collectors.toSet());
        this.cycleSubspanGroupIndexDtos = cycleSubspanGroupIndexDtos;
        this.cycleSubspanGroupViewDtos = cycleSubspanGroupViewDtos;
        this.maxCycleSubspanIndexZeroIndexed = maxCycleSubspanIndexZeroIndexed;
        this.cycleLengthInSeconds = cycleSubspans.stream().findFirst().orElseThrow().getCycle().getCycleLengthInSeconds();
        this.cycle = this.cycleSubspans.stream().findFirst().orElseThrow().getCycle();

        computeCachedData();
    }

    private void computeCachedData() {
        for (int i = 0; i < cycleSubspanGroupIndexDtos.length; i++) {
            CycleSubspanGroupIndexDto cycleSubspanGroupIndexDto = cycleSubspanGroupIndexDtos[i];
            idToGroupIndexMap.put(cycleSubspanGroupIndexDto.cycleSubspanGroupId(), cycleSubspanGroupIndexDto);
        }
        cachePhaseDifferenceValues();
        cacheSeedSequence();
    }

    private void cachePhaseDifferenceValues() {
        List<CycleSubspan> cycleSubspanArrayList = new ArrayList<>(this.cycleSubspans);
        CartesianProduct<CycleSubspan> product = new CartesianProduct<>(List.of(cycleSubspanArrayList, cycleSubspanArrayList));

        while (product.hasNextList()) {
            List<CycleSubspan> nextList = product.getNextList();
            cachePairOfPeriods(nextList);
        }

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

    private void cachePairOfPeriods(List<CycleSubspan> cycleSubspans) {
        if (cycleSubspans.size() != 2) throw new IllegalArgumentException("Must be pair!");
        ArrayList<CycleSubspan> timetablePeriods1 = new ArrayList<>(cycleSubspans);
        CycleSubspan period1 = timetablePeriods1.get(0);
        CycleSubspan period2 = timetablePeriods1.get(1);

        double phaseDifference = calculatePhaseDifference(period1, period2);
        addToPhaseCache(phaseDifference, period1, period2);
    }

    public CycleSubspan getNearestPeriodFromPhase(double phase, Set<CycleSubspan> possiblePeriods) {
        double normalisedPhase = normalisePhaseDelta(phase);


        Optional<CycleSubspan> min = possiblePeriods.stream()
                .min(Comparator
                        .comparingDouble(tPeriod -> {
                            double diff = Math.abs(this.getPhase(tPeriod) - normalisedPhase);
                            return Math.min(diff, 1-diff);
                        }
                        )
                );
        if (min.isPresent()) return min.get();
        else throw new IllegalArgumentException("Timetable not found.");

    }

    private double calculatePhaseDifference(CycleSubspan period1, CycleSubspan period2) {
        /**
         * This method returns 0 when the arguments are the same period.
         * */

        if (period1.equals(period2)) return 0D;

        double period1Phase = getPhase(period1);
        double period2phase = getPhase(period2);
        double phaseDifference1 = normalisePhaseDelta(period1Phase - period2phase);
        double phaseDifference2 = normalisePhaseDelta(period2phase - period1Phase);
        return Math.min(phaseDifference1, phaseDifference2);
    }

    private void addToPhaseCache(double phaseDifference, CycleSubspan period1, CycleSubspan period2) {
        absPhaseDifferenceCache.computeIfAbsent(period1, k -> new HashMap<>()).put(period2, phaseDifference);
        absPhaseDifferenceCache.computeIfAbsent(period2, k -> new HashMap<>()).put(period1, phaseDifference);
    }

    public static double normalisePhaseDelta(double number) {
        if (number > 0) {
            return number - Math.floor(number);
        } else {
            return (Math.floor(number)*-1) + number;
        }
    }

    public double getPhase(CycleSubspan period) {
        double secondOfDay = period.getStartTime().toSecondOfDay();
        double cycleDayValue = period.getZeroIndexedCycleDay();
        double totalSeconds = cycleDayValue * SECONDS_IN_A_DAY + secondOfDay;
        return totalSeconds / this.getCycleLengthInSeconds();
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

    public Stream<CycleSubspan> getAvailablePeriods(Set<CycleSubspan> enrolledPeriods) {
        return cycleSubspans.stream().filter(tp -> !enrolledPeriods.contains(tp));
    }

    public Stream<CycleSubspanGroup> streamAvailableLessons(Set<CycleSubspan> enrolledPeriods, int size) {
        return getLessons(size).filter(lesson -> {
            for (CycleSubspan tp: lesson.getCycleSubspansList()
                 ) {
                if (enrolledPeriods.contains(tp)) return false;
            }
            return true;
        });
    }

    public Stream<CycleSubspanGroup> getLessons(int size) {
        if (size < 1) {
            return Stream.empty();
        }

        else return cycleSubspanGroups.stream().filter(combinedCycleTimeSpan -> combinedCycleTimeSpan.getSize()==size);

    }

    public Set<CycleSubspan> getCycleSubspans() {
        return new HashSet<>(this.cycleSubspans);
    }

    public long getCycleLengthInSeconds() {
        return this.cycleLengthInSeconds;
    }

    public Set<CycleSubspanGroup> getAllCycleSubspanGroups() {
        return Set.copyOf(cycleSubspanGroups);
    }

    public Set<CycleSubspanJoin> getCycleSubspanJoins() {
        return this.cycleSubspanJoinSet;
    }

    public DayOfWeek getCycleStartDay() {
        return this.cycle.getCycleStartDay();
    }

    public Long getCycleId() {
        return cycle.getId();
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
        return cycleSubspanGroupViewDtos[(Maths.correctToZeroIndexing(cycleSubspanGroupIndexDto.cycleSubspanGroupIndex()))];
    }
}
