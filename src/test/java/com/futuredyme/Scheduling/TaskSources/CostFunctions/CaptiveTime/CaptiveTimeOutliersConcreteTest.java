package com.futuredyme.Scheduling.TaskSources.CostFunctions.CaptiveTime;

import com.futuredyme.Entities.Time.CycleSlice;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CaptiveTimeOutliersConcreteTest {

    public static final int TEST_CYCLE_DAY = 0;
    public static final int OTHER_CYCLE_DAY = 1;

    // Start Times
    public static final LocalTime MORNING_START = LocalTime.of(9, 0);
    public static final LocalTime ONE_HOUR_BEFORE_MORNING_START = MORNING_START.minusHours(1);
    public static final LocalTime FIFTEEN_MINUTES_BEFORE_MORNING_START = MORNING_START.minusMinutes(15);
    public static final LocalTime HALF_HOUR_AFTER_MORNING_START = MORNING_START.plusMinutes(30);
    public static final LocalTime FIFTEEN_MINUTES_AFTER_MORNING_START = MORNING_START.plusMinutes(15);
    public static final LocalTime EVENING_START = LocalTime.of(17, 0);
    public static final LocalTime HALF_HOUR_BEFORE_EVENING_START = EVENING_START.minusMinutes(30);

    // End Times
    public static final LocalTime MORNING_END = LocalTime.of(10, 0);
    public static final LocalTime HALF_HOUR_AFTER_MORNING_END = MORNING_END.plusMinutes(30);
    public static final LocalTime EVENING_END = LocalTime.of(18, 0);
    public static final LocalTime ONE_HOUR_AFTER_EVENING_END = EVENING_END.plusHours(1);
    public static final LocalTime HALF_HOUR_BEFORE_EVENING_END = EVENING_END.minusMinutes(30);
    public static final LocalTime FIFTEEN_MINUTES_BEFORE_EVENING_END = EVENING_END.minusMinutes(15);
    public static final LocalTime FIFTEEN_MINUTES_AFTER_EVENING_END = EVENING_END.plusMinutes(15);

    // Other Times
    public static final LocalTime MIDDAY = LocalTime.of(12, 0);

    // Slices
    private final GenericCycleSlice morningSlice = new GenericCycleSlice(MORNING_START, MORNING_END, TEST_CYCLE_DAY);
    private final GenericCycleSlice eveningSlice = new GenericCycleSlice(EVENING_START, EVENING_END, TEST_CYCLE_DAY);
    private final GenericCycleSlice halfHourLaterMorningSlice = new GenericCycleSlice(HALF_HOUR_AFTER_MORNING_START, HALF_HOUR_AFTER_MORNING_END, TEST_CYCLE_DAY);
    private final GenericCycleSlice halfHourEarlierEveningSlice = new GenericCycleSlice(HALF_HOUR_BEFORE_EVENING_START, HALF_HOUR_BEFORE_EVENING_END, TEST_CYCLE_DAY);
    private final GenericCycleSlice OVERLAPPING_ONLY_THE_MORNING_SLICE_REQUIRES_THE_LATER_MORNING_SLICE_TO_BE_REPLACED_AS_OUTLIER = new GenericCycleSlice(FIFTEEN_MINUTES_BEFORE_MORNING_START, FIFTEEN_MINUTES_AFTER_MORNING_START, TEST_CYCLE_DAY);
    private final GenericCycleSlice internalSlice = new GenericCycleSlice(MORNING_END, MIDDAY, TEST_CYCLE_DAY);
    private final GenericCycleSlice oneHourEarlierMorning = new GenericCycleSlice(ONE_HOUR_BEFORE_MORNING_START, MORNING_START, TEST_CYCLE_DAY);
    private final GenericCycleSlice oneHourLaterEvening = new GenericCycleSlice(EVENING_END, ONE_HOUR_AFTER_EVENING_END, TEST_CYCLE_DAY);
    private final GenericCycleSlice differentCycleDay = new GenericCycleSlice(MORNING_START, EVENING_END, OTHER_CYCLE_DAY);

    private final CycleSlice OVERLAPPING_ONLY_THE_LATEST_END_TIME_REQUIRES_THE_EARLIER_END_TIME_TO_BE_REPLACED = new GenericCycleSlice(FIFTEEN_MINUTES_BEFORE_EVENING_END, FIFTEEN_MINUTES_AFTER_EVENING_END, TEST_CYCLE_DAY);
    private final OutlierPair noOverlapPair = new OutlierPair(morningSlice, eveningSlice);
    private final OutlierPair innerOverlapPair = new OutlierPair(halfHourLaterMorningSlice, halfHourEarlierEveningSlice);


    @Test
    void testCaptiveTimeOutliersWithNoPriorOverlaps() {
        CaptiveTimeOutliersConcrete captiveTimeOutliersConcrete = new CaptiveTimeOutliersConcrete(
                Map.of(TEST_CYCLE_DAY, List.of(noOverlapPair)),
                Map.of(TEST_CYCLE_DAY, List.of(new ConcurrencySliceAsList(List.of(morningSlice), morningSlice), new ConcurrencySliceAsList(List.of(eveningSlice), eveningSlice)))
        );

        assertSame(captiveTimeOutliersConcrete.computeCaptiveTimeDelta(internalSlice), Duration.ZERO);
        assertEquals(captiveTimeOutliersConcrete.computeCaptiveTimeDelta(oneHourEarlierMorning), Duration.ofHours(1));
        assertEquals(captiveTimeOutliersConcrete.computeCaptiveTimeDelta(oneHourLaterEvening), Duration.ofHours(1));
        assertEquals(captiveTimeOutliersConcrete.computeCaptiveTimeDelta(morningSlice), Duration.between(morningSlice.getStartTime(), morningSlice.getEndTime()));
        assertEquals(captiveTimeOutliersConcrete.computeCaptiveTimeDelta(differentCycleDay), Duration.between(differentCycleDay.getStartTime(), differentCycleDay.getEndTime()));

    }

    @Test
    void testCaptiveTimeOutliersWithOnePriorOverlap() {
        CaptiveTimeOutliersConcrete captiveTimeOutliersConcrete = new CaptiveTimeOutliersConcrete(
                Map.of(TEST_CYCLE_DAY, List.of(noOverlapPair, innerOverlapPair)),
                Map.of(TEST_CYCLE_DAY, List.of(
                        new ConcurrencySliceAsList(List.of(morningSlice), new GenericCycleSlice(MORNING_START, HALF_HOUR_AFTER_MORNING_START, TEST_CYCLE_DAY)),
                        new ConcurrencySliceAsList(List.of(morningSlice, halfHourLaterMorningSlice), new GenericCycleSlice(HALF_HOUR_AFTER_MORNING_START, MORNING_END, TEST_CYCLE_DAY)),
                        new ConcurrencySliceAsList(List.of(halfHourLaterMorningSlice), new GenericCycleSlice(MORNING_END, HALF_HOUR_AFTER_MORNING_END, TEST_CYCLE_DAY)),
                        new ConcurrencySliceAsList(List.of(halfHourEarlierEveningSlice), new GenericCycleSlice(HALF_HOUR_BEFORE_EVENING_START, EVENING_START, TEST_CYCLE_DAY)),
                        new ConcurrencySliceAsList(List.of(halfHourEarlierEveningSlice, eveningSlice), new GenericCycleSlice(EVENING_START, HALF_HOUR_BEFORE_EVENING_END, TEST_CYCLE_DAY)),
                        new ConcurrencySliceAsList(List.of(eveningSlice), new GenericCycleSlice(HALF_HOUR_BEFORE_EVENING_END, EVENING_END, TEST_CYCLE_DAY))
                ))
        );

        /*
         * Re-testing assertions from no overlap test - for sanity!
         * */
        assertSame(captiveTimeOutliersConcrete.computeCaptiveTimeDelta(internalSlice), Duration.ZERO);
        assertEquals(captiveTimeOutliersConcrete.computeCaptiveTimeDelta(oneHourEarlierMorning), Duration.ofHours(1));
        assertEquals(captiveTimeOutliersConcrete.computeCaptiveTimeDelta(oneHourLaterEvening), Duration.ofHours(1));
        assertEquals(captiveTimeOutliersConcrete.computeCaptiveTimeDelta(morningSlice), Duration.between(morningSlice.getStartTime(), morningSlice.getEndTime()));
        assertEquals(captiveTimeOutliersConcrete.computeCaptiveTimeDelta(differentCycleDay), Duration.between(differentCycleDay.getStartTime(), differentCycleDay.getEndTime()));

        /*
        * Testing that overlapping only the most extreme outliers requires the next inner set to be expanded.
        * */
        assertEquals(captiveTimeOutliersConcrete.computeCaptiveTimeDelta(OVERLAPPING_ONLY_THE_MORNING_SLICE_REQUIRES_THE_LATER_MORNING_SLICE_TO_BE_REPLACED_AS_OUTLIER), Duration.between(FIFTEEN_MINUTES_BEFORE_MORNING_START, HALF_HOUR_AFTER_MORNING_START));
        assertEquals(captiveTimeOutliersConcrete.computeCaptiveTimeDelta(OVERLAPPING_ONLY_THE_LATEST_END_TIME_REQUIRES_THE_EARLIER_END_TIME_TO_BE_REPLACED), Duration.between(HALF_HOUR_BEFORE_EVENING_END, FIFTEEN_MINUTES_AFTER_EVENING_END));

    }
   @Test
    void testCaptiveTimeOutliersCreatedViaTheFactory() {
       List<GenericCycleSlice> cycleSliceList = List.of(morningSlice, halfHourLaterMorningSlice, halfHourEarlierEveningSlice, eveningSlice);
       CaptiveTimeOutliers captiveTimeOutliers = CaptiveTimeOutliersFactory.create(cycleSliceList);

       /*
         * Re-testing assertions from no overlap test - for sanity!
         * */
        assertSame(captiveTimeOutliers.computeCaptiveTimeDelta(internalSlice), Duration.ZERO);
        assertEquals(captiveTimeOutliers.computeCaptiveTimeDelta(oneHourEarlierMorning), Duration.ofHours(1));
        assertEquals(captiveTimeOutliers.computeCaptiveTimeDelta(oneHourLaterEvening), Duration.ofHours(1));
        assertEquals(captiveTimeOutliers.computeCaptiveTimeDelta(morningSlice), Duration.between(morningSlice.getStartTime(), morningSlice.getEndTime()));
        assertEquals(captiveTimeOutliers.computeCaptiveTimeDelta(differentCycleDay), Duration.between(differentCycleDay.getStartTime(), differentCycleDay.getEndTime()));

        /*
        * Testing that overlapping only the most extreme outliers requires the next inner set to be expanded.
        * */
        assertEquals(captiveTimeOutliers.computeCaptiveTimeDelta(OVERLAPPING_ONLY_THE_MORNING_SLICE_REQUIRES_THE_LATER_MORNING_SLICE_TO_BE_REPLACED_AS_OUTLIER), Duration.between(FIFTEEN_MINUTES_BEFORE_MORNING_START, HALF_HOUR_AFTER_MORNING_START));
        assertEquals(captiveTimeOutliers.computeCaptiveTimeDelta(OVERLAPPING_ONLY_THE_LATEST_END_TIME_REQUIRES_THE_EARLIER_END_TIME_TO_BE_REPLACED), Duration.between(HALF_HOUR_BEFORE_EVENING_END, FIFTEEN_MINUTES_AFTER_EVENING_END));

    }

}