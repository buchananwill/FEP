package com.futuredyme.Data.Scheduling;

import com.futuredyme.Data.EducationScheduling.Boxes.PeriodCapacity;
import com.futuredyme.Data.Interface.ITimetable;
import com.futuredyme.Utils.Collatz;
import com.futuredyme.Utils.NDiagonalMatrix;

import java.time.Duration;
import java.util.*;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static com.futuredyme.Data.Scheduling.Timetable.SECONDS_IN_A_DAY;

public class TimetableQuery {

    private static final int DAYS_IN_A_WEEK = 7;
    private final ITimetable timetable;

    private final NDiagonalMatrix<Double> absPhaseDifferenceCache = new NDiagonalMatrix<>();
    private final List<TimetablePeriod> periodSeedList = new ArrayList<>();

    public TimetableQuery(ITimetable timetable) {
        this.timetable = timetable;
        cachePhaseDifferenceValues();
        cacheSeedSequence();
    }

    private void cacheSeedSequence() {
        Set<TimetablePeriod> unsequencedPeriods = new HashSet<>(timetable.getPeriods());
        int currentSeed = Collatz.PRINCIPAL_SEED;
        while (unsequencedPeriods.size() > 0) {
            double phase = Collatz.mantissaBase2(currentSeed);
            TimetablePeriod period = getNearestPeriodFromPhase(phase, unsequencedPeriods);
            periodSeedList.add(period);
            unsequencedPeriods.remove(period);
            currentSeed = Collatz.next(currentSeed);
            if (currentSeed==1) currentSeed = Collatz.PRINCIPAL_SEED;
        }
    }

    private void cachePhaseDifferenceValues() {
        int countPeriods = timetable.getPeriods().size();
        for (int tPeriod1 = 0; tPeriod1 < countPeriods; tPeriod1++) {
            TimetablePeriod firstPeriod = timetable.getPeriods().get(tPeriod1);
            for (int tPeriod2 = 0; tPeriod2 < countPeriods; tPeriod2++) {
                TimetablePeriod secondPeriod = timetable.getPeriods().get(tPeriod2);
                double phaseDifference = calculatePhaseDifference(firstPeriod, secondPeriod);
                absPhaseDifferenceCache.put(phaseDifference, firstPeriod, secondPeriod);
            }
        }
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
        return absPhaseDifferenceCache.get(period1, period2);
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
        /**
         *
         * TODO Currently skews towards Week 1: investigate this!
         *
         * **/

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
        // TODO either this isn't working.... or the OfferFee method in CycleFactory
        long betweenPeriods = phaseToSeconds(getPhaseDifference(period, otherPeriod));
        long minimumSeconds = minimum.toSeconds();
        return betweenPeriods < minimum.toSeconds();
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
        return new PeriodCapacity(timetable.getPeriods().size(), getAllPeriods());
    }

    public long getCycleLengthInSeconds() {
        return timetable.getCycleLengthInSeconds();
    }
}
