package com.futuredyme.Data.Scheduling;

import com.futuredyme.Data.EducationScheduling.Boxes.PeriodCapacity;
import com.futuredyme.Utils.CartesianProduct;
import com.futuredyme.Utils.Collatz;

import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static com.futuredyme.Data.Scheduling.Timetable.SECONDS_IN_A_DAY;

public class TimetableQuery {

    private static final int DAYS_IN_A_WEEK = 7;
    private final ITimetable timetable;

    private final Map<TimetablePeriod, Map<TimetablePeriod, Double>> absPhaseDifferenceCache = new HashMap<>();
    private final List<TimetablePeriod> periodSeedList = new ArrayList<>();

    public TimetableQuery(ITimetable timetable) {
        this.timetable = timetable;
        cachePhaseDifferenceValues();
        cacheSeedSequence();
    }

    private void cacheSeedSequence() {
        Set<TimetablePeriod> unsequencedPeriods = new HashSet<>(timetable.getPeriods());
        int currentSeed = Collatz.PRINCIPAL_SEED;
        while (!unsequencedPeriods.isEmpty()) {
            double phase = Collatz.mantissaBase2(currentSeed);
            TimetablePeriod period = getNearestPeriodFromPhase(phase, unsequencedPeriods);
            periodSeedList.add(period);
            unsequencedPeriods.remove(period);
            currentSeed = Collatz.next(currentSeed);
            if (currentSeed==1) currentSeed = Collatz.PRINCIPAL_SEED;
        }
    }

    private void cachePhaseDifferenceValues() {
        List<TimetablePeriod> timetablePeriods = new ArrayList<>(timetable.getPeriods());
        CartesianProduct<TimetablePeriod> product = new CartesianProduct<>(List.of(timetablePeriods, timetablePeriods));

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
            List<TimetablePeriod> nextList = product.getNextList();
            cachePairOfPeriods(nextList);
        }

    }

    private void cachePairOfPeriods(List<TimetablePeriod> timetablePeriods) {
        if (timetablePeriods.size() != 2) throw new IllegalArgumentException("Must be pair!");
        ArrayList<TimetablePeriod> timetablePeriods1 = new ArrayList<>(timetablePeriods);
        TimetablePeriod period1 = timetablePeriods1.get(0);
        TimetablePeriod period2 = timetablePeriods1.get(1);

//        if (period1.getZeroIndexedCycleDay()==1 && period2.getZeroIndexedCycleDay()==1){
//            System.out.println("Danger");
//        }

        double phaseDifference = calculatePhaseDifference(period1, period2);
        addToPhaseCache(phaseDifference, period1, period2);
    }

    private void addToPhaseCache(double phaseDifference, TimetablePeriod period1, TimetablePeriod period2) {
        absPhaseDifferenceCache.computeIfAbsent(period1, k -> new HashMap<>()).put(period2, phaseDifference);
        absPhaseDifferenceCache.computeIfAbsent(period2, k -> new HashMap<>()).put(period1, phaseDifference);
    }


    public Duration shortestDurationBetween(TimetablePeriod period1, TimetablePeriod period2) {
        /**
         * This method returns nearly a full cycle when the arguments are the same period.
         * */

        if (period1.equals(period2)) return Duration.ofSeconds(timetable.getCycleLengthInSeconds()-period1.getDuration().toSeconds());

        TimetablePeriod firstPeriod = period1.isBefore(period2) ? period1 : period2;
        TimetablePeriod secondPeriod = firstPeriod == period1 ? period2 : period1;

        Duration durationForwards = Duration.between(firstPeriod.getEndTime(), secondPeriod.getStartTime());
        Duration durationBackwards = Duration.between(secondPeriod.getEndTime(), firstPeriod.getStartTime());

        int daysDifference = secondPeriod.getDayOfWeek().getValue() - firstPeriod.getDayOfWeek().getValue();
        int weekDifference = secondPeriod.getZeroIndexedWeekNumber() - firstPeriod.getZeroIndexedWeekNumber();
        int totalDaysForwards = daysDifference + weekDifference * 7;
        int totalDaysWrapped = timetable.getCycleLengthInDays() - totalDaysForwards;

        Duration totalTimeForwards = Duration.ofSeconds(durationForwards.toSeconds()).plusDays(totalDaysForwards);
        Duration totalTimeBackwards = Duration.ofSeconds(durationBackwards.toSeconds()).plusDays(totalDaysWrapped);

        return totalTimeForwards.compareTo(totalTimeBackwards) < 0 ? totalTimeForwards : totalTimeBackwards;
    }

    private double calculatePhaseDifference(TimetablePeriod period1, TimetablePeriod period2) {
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



    public double getPhaseDifference(TimetablePeriod period1, TimetablePeriod period2) {

        return absPhaseDifferenceCache.get(period1).get(period2);
    }


    public Stream<LessonTime> getLessons(int size) {
        if (size < 1) {
            return Stream.empty();
        }

        return IntStream.range(0, timetable.getPeriods().size() - size + 1)
                .mapToObj(i -> timetable.getPeriods().subList(i, i + size))
                .filter(this::isContinuousLesson)
                .map(LessonTime::new);
    }

    // TODO replace this logic with cached and/or user defined values for valid LessonTime subdomains.
    private boolean isContinuousLesson(List<TimetablePeriod> potentialSpread) {
        Duration epsilon = Duration.ofSeconds(1);
        Collections.sort(potentialSpread);
        for (int period = 0; period < potentialSpread.size() - 1; period++) {
            TimetablePeriod period1 = potentialSpread.get(period);
            TimetablePeriod period2 = potentialSpread.get(period + 1);
            if ((period1.getZeroIndexedWeekNumber() != period2.getZeroIndexedWeekNumber()) ||
                    (period1.getDayOfWeek() != period2.getDayOfWeek()) ||
                    (epsilon.minus(shortestDurationBetween(period1, period2)).isNegative()
                    )
            ) return false;
        }
        return true;
    }

    public TimetablePeriod getIdealPeriod(int seed) {

        if (seed >= periodSeedList.size()) {
            seed = seed % periodSeedList.size();
        }

        return periodSeedList.get(seed);

    }
    public TimetablePeriod getNearestPeriodFromPhase(double phase, Set<TimetablePeriod> possiblePeriods) {
        double normalisedPhase = normalisePhaseDelta(phase);


        Optional<TimetablePeriod> min = possiblePeriods.stream()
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

    public double getPhase(TimetablePeriod period) {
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
        TimetablePeriod firstPeriod = timetable.getPeriods().get(0);
        return getPhase(firstPeriod);
    }

    public double getEndTimePhase() {
        TimetablePeriod lastPeriod = timetable.getPeriods().get(timetable.getPeriods().size() - 1);
        return getPhase(lastPeriod);
    }

    public long getEnclosure() {
        return phaseToSeconds(getEndTimePhase()) - phaseToSeconds(getStartTimePhase());
    }

    public int countPeriods(int dayNum) {
        return (int) timetable.stream().filter(period -> period.getZeroIndexedCycleDay() == dayNum).count();
    }

    public boolean proximityViolation(TimetablePeriod period, TimetablePeriod otherPeriod, Duration minimum) {

        long betweenPeriods = phaseToSeconds(getPhaseDifference(period, otherPeriod));
        long minimumSeconds = minimum.toSeconds();
        return betweenPeriods < minimumSeconds;
    }

    public Stream<TimetablePeriod> getAvailablePeriods(Set<TimetablePeriod> enrolledPeriods) {
        return timetable.stream().filter(tp -> !enrolledPeriods.contains(tp));
    }

    public Stream<LessonTime> streamAvailableLessons(Set<TimetablePeriod> enrolledPeriods, int size) {
        return getLessons(size).filter(lesson -> {
            for (TimetablePeriod tp: lesson.getTimetablePeriods()
                 ) {
                if (enrolledPeriods.contains(tp)) return false;
            }
            return true;
        });
    }

    public Set<TimetablePeriod> getAllPeriods() {
        return new HashSet<>(timetable.getPeriods());
    }


    public PeriodCapacity getStartingCapacity() {
        return new PeriodCapacity(getAllPeriods());
    }

    public long getCycleLengthInSeconds() {
        return timetable.getCycleLengthInSeconds();
    }

    public Set<LessonTime> getLessonsAllSizes() {
        Set<Integer> validLessonTimeSizes = timetable.getValidLessonTimeSizes();
        return validLessonTimeSizes.stream().flatMap(this::getLessons)
                .collect(Collectors.toSet());
    }
}
