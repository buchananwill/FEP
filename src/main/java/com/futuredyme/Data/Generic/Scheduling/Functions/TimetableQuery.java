package com.futuredyme.Data.Generic.Scheduling.Functions;

import com.futuredyme.Data.Generic.Scheduling.Models.CombinedCycleSubSpan;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubSpan;
import com.futuredyme.Utils.CartesianProduct;
import com.futuredyme.Utils.Collatz;

import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class TimetableQuery {

    public static final int SECONDS_IN_A_DAY = 86400;
    private static final int DAYS_IN_A_WEEK = 7;
    private final CycleModel timetable;

    private final Map<CycleSubSpan, Map<CycleSubSpan, Double>> absPhaseDifferenceCache = new HashMap<>();
    private final List<CycleSubSpan> periodSeedList = new ArrayList<>();

    public TimetableQuery(CycleModel timetable) {
        this.timetable = timetable;
        cachePhaseDifferenceValues();
        cacheSeedSequence();
    }

    private void cacheSeedSequence() {
        Set<CycleSubSpan> unsequencedPeriods = new HashSet<>(timetable.getCycleTimeSpans());
        int currentSeed = Collatz.PRINCIPAL_SEED;
        while (!unsequencedPeriods.isEmpty()) {
            double phase = Collatz.mantissaBase2(currentSeed);
            CycleSubSpan period = getNearestPeriodFromPhase(phase, unsequencedPeriods);
            periodSeedList.add(period);
            unsequencedPeriods.remove(period);
            currentSeed = Collatz.next(currentSeed);
            if (currentSeed==1) currentSeed = Collatz.PRINCIPAL_SEED;
        }
    }

    private void cachePhaseDifferenceValues() {
        List<CycleSubSpan> cycleSubSpans = new ArrayList<>(timetable.getCycleTimeSpans());
        CartesianProduct<CycleSubSpan> product = new CartesianProduct<>(List.of(cycleSubSpans, cycleSubSpans));

//        int countPeriods = periodList.size();
//        for (int tPeriod1 = 0; tPeriod1 < countPeriods; tPeriod1++) {
//            TimetablePeriod firstPeriod = periodList.get(tPeriod1);
//            for (int tPeriod2 = 0; tPeriod2 < countPeriods; tPeriod2++) {
//                TimetablePeriod secondPeriod = periodList.get(tPeriod2);
//                double phaseDifference = calculatePhaseDifference(firstPeriod, secondPeriod);
//                absPhaseDifferenceCache.put(phaseDifference, firstPeriod, secondPeriod);
//            }
//        }
        while (product.hasNextList()) {
            List<CycleSubSpan> nextList = product.getNextList();
            cachePairOfPeriods(nextList);
        }

    }

    private void cachePairOfPeriods(List<CycleSubSpan> cycleSubSpans) {
        if (cycleSubSpans.size() != 2) throw new IllegalArgumentException("Must be pair!");
        ArrayList<CycleSubSpan> timetablePeriods1 = new ArrayList<>(cycleSubSpans);
        CycleSubSpan period1 = timetablePeriods1.get(0);
        CycleSubSpan period2 = timetablePeriods1.get(1);

//        if (period1.getZeroIndexedCycleDay()==1 && period2.getZeroIndexedCycleDay()==1){
//            System.out.println("Danger");
//        }

        double phaseDifference = calculatePhaseDifference(period1, period2);
        addToPhaseCache(phaseDifference, period1, period2);
    }

    private void addToPhaseCache(double phaseDifference, CycleSubSpan period1, CycleSubSpan period2) {
        absPhaseDifferenceCache.computeIfAbsent(period1, k -> new HashMap<>()).put(period2, phaseDifference);
        absPhaseDifferenceCache.computeIfAbsent(period2, k -> new HashMap<>()).put(period1, phaseDifference);
    }




    private double calculatePhaseDifference(CycleSubSpan period1, CycleSubSpan period2) {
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



    public double getPhaseDifference(CycleSubSpan period1, CycleSubSpan period2) {
        if (period1 == null || period2 == null)
            throw new IllegalArgumentException("Cannot check null periods.");
        return absPhaseDifferenceCache.get(period1).get(period2);
    }


    public Stream<CombinedCycleSubSpan> getLessons(int size) {
        if (size < 1) {
            return Stream.empty();
        }

        else return timetable.getValidCombinedCycleTimeSpans().stream().filter(combinedCycleTimeSpan -> combinedCycleTimeSpan.getSize()==size);

//        return IntStream.range(0, timetable.getCycleTimeSpans().size() - size + 1)
//                .mapToObj(i -> timetable.getCycleTimeSpans().subList(i, i + size))
//                .filter(this::isContinuousLesson)
//                .map(CombinedCycleTimeSpan::new);
    }

//    private boolean isContinuousLesson(List<CycleTimeSpan> potentialSpread) {
//        Duration epsilon = Duration.ofSeconds(1);
//        Collections.sort(potentialSpread);
//        for (int period = 0; period < potentialSpread.size() - 1; period++) {
//            CycleTimeSpan period1 = potentialSpread.get(period);
//            CycleTimeSpan period2 = potentialSpread.get(period + 1);
//            if ((period1.getZeroIndexedCycleDay() != period2.getZeroIndexedCycleDay()) ||
//                    (epsilon.minus(shortestDurationBetween(period1, period2)).isNegative()
//                    )
//            ) return false;
//            if (period1.getStartTime().equals(LocalTime.of(9,40))) return false;
//            if (period1.getStartTime().equals(LocalTime.of(10,25))) return false;
//        }
//        return true;
//    }
    /**
     * This method returns nearly a full cycle when the arguments are the same period.
     * */
//    public Duration shortestDurationBetween(CycleTimeSpan period1, CycleTimeSpan period2) {
//
//        if (period1.equals(period2)) return Duration.ofSeconds(timetable.getCycleLengthInSeconds()-period1.getDuration().toSeconds());
//
//        CycleTimeSpan firstPeriod = period1.compareTo(period2) < 0 ? period1 : period2;
//        CycleTimeSpan secondPeriod = firstPeriod == period1 ? period2 : period1;
//
//        Duration durationForwards = Duration.between(firstPeriod.getEndTime(), secondPeriod.getStartTime());
//        Duration durationBackwards = Duration.between(secondPeriod.getEndTime(), firstPeriod.getStartTime());
//
//        int daysDifference = secondPeriod.getZeroIndexedCycleDay() - firstPeriod.getZeroIndexedCycleDay();
//        int weekDifference = secondPeriod.getZeroIndexedWeekNumber() - firstPeriod.getZeroIndexedWeekNumber();
//        int totalDaysForwards = daysDifference + weekDifference * 7;
//        int totalDaysWrapped = timetable.getCycleLengthInDays() - totalDaysForwards;
//
//        Duration totalTimeForwards = Duration.ofSeconds(durationForwards.toSeconds()).plusDays(totalDaysForwards);
//        Duration totalTimeBackwards = Duration.ofSeconds(durationBackwards.toSeconds()).plusDays(totalDaysWrapped);
//
//        return totalTimeForwards.compareTo(totalTimeBackwards) < 0 ? totalTimeForwards : totalTimeBackwards;
//    }

    public CycleSubSpan getIdealPeriod(int seed) {

        if (seed >= periodSeedList.size()) {
            seed = seed % periodSeedList.size();
        }

        return periodSeedList.get(seed);

    }
    public CycleSubSpan getNearestPeriodFromPhase(double phase, Set<CycleSubSpan> possiblePeriods) {
        double normalisedPhase = normalisePhaseDelta(phase);


        Optional<CycleSubSpan> min = possiblePeriods.stream()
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

    private long phaseToSeconds(double phase) {
        if (phase > 1 || phase < 0) phase = TimetableQuery.normalisePhaseDelta(phase);
        return (long) (phase * timetable.getCycleLengthInSeconds());
    }

    public static double normalisePhaseDelta(double number) {
        if (number > 0) {
            return number - Math.floor(number);
        } else {
            return (Math.floor(number)*-1) + number;
        }
    }

    public double getPhase(CycleSubSpan period) {
        double secondOfDay = period.getStartTime().toSecondOfDay();
        double cycleDayValue = period.getZeroIndexedCycleDay();
//        double dayValue = period.getDayOfWeek().getValue() - 1; // DayOfWeek is 1-7, so a period on Monday has 0 days elapsed.
        double weekDifferencekValue = period.getZeroIndexedWeekNumber(); // Week numbering starts at 0
//                + weekValue * 7;
        double totalSeconds = cycleDayValue * SECONDS_IN_A_DAY + secondOfDay;
        double phase = totalSeconds / timetable.getCycleLengthInSeconds();
        return phase;
    }

    public double getStartTimePhase() {
        CycleSubSpan firstPeriod = timetable.getCycleTimeSpans().get(0);
        return getPhase(firstPeriod);
    }

    public double getEndTimePhase() {
        CycleSubSpan lastPeriod = timetable.getCycleTimeSpans().get(timetable.getCycleTimeSpans().size() - 1);
        return getPhase(lastPeriod);
    }

    public long getEnclosure() {
        return phaseToSeconds(getEndTimePhase()) - phaseToSeconds(getStartTimePhase());
    }

    public int countPeriods(int dayNum) {
        return (int) timetable.stream().filter(period -> period.getZeroIndexedCycleDay() == dayNum).count();
    }

    public boolean proximityViolation(CycleSubSpan period, CycleSubSpan otherPeriod, Duration minimum) {

        long betweenPeriods = phaseToSeconds(getPhaseDifference(period, otherPeriod));
        long minimumSeconds = minimum.toSeconds();
        return betweenPeriods < minimumSeconds;
    }

    public Stream<CycleSubSpan> getAvailablePeriods(Set<CycleSubSpan> enrolledPeriods) {
        return timetable.stream().filter(tp -> !enrolledPeriods.contains(tp));
    }

    public Stream<CombinedCycleSubSpan> streamAvailableLessons(Set<CycleSubSpan> enrolledPeriods, int size) {
        return getLessons(size).filter(lesson -> {
            for (CycleSubSpan tp: lesson.getCycleTimeSpansList()
                 ) {
                if (enrolledPeriods.contains(tp)) return false;
            }
            return true;
        });
    }

    public Set<CycleSubSpan> getAllPeriods() {
        return new HashSet<>(timetable.getCycleTimeSpans());
    }

    public long getCycleLengthInSeconds() {
        return timetable.getCycleLengthInSeconds();
    }

    public Set<CombinedCycleSubSpan> getLessonsAllSizes() {
        Set<Integer> validLessonTimeSizes = timetable.getValidCombinedCycleSubSpanSizes();
        return validLessonTimeSizes.stream().flatMap(this::getLessons)
                .collect(Collectors.toSet());
    }
}
