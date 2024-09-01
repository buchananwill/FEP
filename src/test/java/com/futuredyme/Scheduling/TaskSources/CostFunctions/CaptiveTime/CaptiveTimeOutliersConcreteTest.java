package com.futuredyme.Scheduling.TaskSources.CostFunctions.CaptiveTime;

import com.futuredyme.Entities.Time.CycleSlice;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class CaptiveTimeOutliersConcreteTest {

    public static final int TEST_CYCLE_DAY = 0;
    public static final int OTHER_CYCLE_DAY = 1;
    public static final LocalTime EARLIEST_OUTLIER_START = LocalTime.of(9, 0);
    public static final LocalTime FIFTEEN_MINUTES_BEFORE_EARLIEST_START = EARLIEST_OUTLIER_START.minusMinutes(15);
    public static final LocalTime FIFTEEN_MINUTES_BEFORE_LATER_START = EARLIEST_OUTLIER_START.plusMinutes(15);
    public static final GenericCycleSlice OVERLAPPING_ONLY_THE_EARLIEST_START_REQUIRES_THE_LATER_START_TIME_TO_BE_REPLACED = new GenericCycleSlice(FIFTEEN_MINUTES_BEFORE_EARLIEST_START, FIFTEEN_MINUTES_BEFORE_LATER_START, TEST_CYCLE_DAY);
    public static final LocalTime HALF_HOUR_LATER_START_TIME = EARLIEST_OUTLIER_START.plusMinutes(30);
    public static final LocalTime EARLIEST_OUTLIER_END = LocalTime.of(10, 0);
    public static final LocalTime HALF_HOUR_LATER_END_OF_EARLY_OUTLIER = EARLIEST_OUTLIER_END.plusMinutes(30);
    public static final LocalTime LATEST_OUTLIER_START = LocalTime.of(17, 0);
    public static final LocalTime HALF_HOUR_EARLIER_START_OF_LATE_OUTLIER = LATEST_OUTLIER_START.minusMinutes(30);
    public static final LocalTime LATEST_OUTLIER_END = LocalTime.of(18, 0);
    public static final LocalTime HALF_HOUR_EARLIER_END_TIME = LATEST_OUTLIER_END.minusMinutes(30);
    public static final LocalTime MIDDAY = LocalTime.of(12, 0);
    public static final LocalTime FIFTEEN_MINUTES_EARLIER_END_TIME = LATEST_OUTLIER_END.minusMinutes(15);
    public static final LocalTime FIFTEEN_MINUTES_LATER_END_TIME = LATEST_OUTLIER_END.plusMinutes(15);
    private static final CycleSlice OVERLAPPING_ONLY_THE_LATEST_END_TIME_REQUIRES_THE_EARLIER_END_TIME_TO_BE_REPLACED = new GenericCycleSlice(FIFTEEN_MINUTES_EARLIER_END_TIME, FIFTEEN_MINUTES_LATER_END_TIME, TEST_CYCLE_DAY);
    private final GenericCycleSlice earliestOutlier = new GenericCycleSlice(EARLIEST_OUTLIER_START, EARLIEST_OUTLIER_END, TEST_CYCLE_DAY);
    private final GenericCycleSlice latestOutlier = new GenericCycleSlice(LATEST_OUTLIER_START, LATEST_OUTLIER_END, TEST_CYCLE_DAY);
    private final OutlierPair noOverlapPair = new OutlierPair(earliestOutlier, latestOutlier);

    private final GenericCycleSlice halfHourLaterEarlyOutlier = new GenericCycleSlice(HALF_HOUR_LATER_START_TIME, HALF_HOUR_LATER_END_OF_EARLY_OUTLIER, TEST_CYCLE_DAY);
    private final GenericCycleSlice halfHourEarlierLaterOutlier = new GenericCycleSlice(HALF_HOUR_EARLIER_START_OF_LATE_OUTLIER, HALF_HOUR_EARLIER_END_TIME, TEST_CYCLE_DAY);
    private final OutlierPair innerOverlapPair = new OutlierPair(halfHourLaterEarlyOutlier, halfHourEarlierLaterOutlier);

    private final GenericCycleSlice internalSlice = new GenericCycleSlice(EARLIEST_OUTLIER_END, MIDDAY, TEST_CYCLE_DAY);
    private final GenericCycleSlice oneHourEarlierStart = new GenericCycleSlice(EARLIEST_OUTLIER_START.minusHours(1), EARLIEST_OUTLIER_START, TEST_CYCLE_DAY);
    private final GenericCycleSlice oneHourLaterFinish = new GenericCycleSlice(LATEST_OUTLIER_END, LATEST_OUTLIER_END.plusHours(1), TEST_CYCLE_DAY);
    private final GenericCycleSlice differentCycleDay = new GenericCycleSlice(EARLIEST_OUTLIER_START, LATEST_OUTLIER_END, OTHER_CYCLE_DAY);

    @Test
    void testCaptiveTimeOutliersWithNoPriorOverlaps() {
        CaptiveTimeOutliersConcrete captiveTimeOutliersConcrete = new CaptiveTimeOutliersConcrete(
                Map.of(TEST_CYCLE_DAY, List.of(noOverlapPair)),
                Map.of(TEST_CYCLE_DAY, List.of(new ConcurrencySliceAsList(List.of(earliestOutlier), earliestOutlier), new ConcurrencySliceAsList(List.of(latestOutlier), latestOutlier)))
        );

        assertSame(captiveTimeOutliersConcrete.computeCaptiveTimeDelta(internalSlice), Duration.ZERO);
        assertEquals(captiveTimeOutliersConcrete.computeCaptiveTimeDelta(oneHourEarlierStart), Duration.ofHours(1));
        assertEquals(captiveTimeOutliersConcrete.computeCaptiveTimeDelta(oneHourLaterFinish), Duration.ofHours(1));
        assertEquals(captiveTimeOutliersConcrete.computeCaptiveTimeDelta(earliestOutlier), Duration.between(earliestOutlier.getStartTime(), earliestOutlier.getEndTime()));
        assertEquals(captiveTimeOutliersConcrete.computeCaptiveTimeDelta(differentCycleDay), Duration.between(differentCycleDay.getStartTime(), differentCycleDay.getEndTime()));

    }

    @Test
    void testCaptiveTimeOutliersWithOnePriorOverlap() {
        CaptiveTimeOutliersConcrete captiveTimeOutliersConcrete = new CaptiveTimeOutliersConcrete(
                Map.of(TEST_CYCLE_DAY, List.of(noOverlapPair, innerOverlapPair)),
                Map.of(TEST_CYCLE_DAY, List.of(
                        new ConcurrencySliceAsList(List.of(earliestOutlier), new GenericCycleSlice(EARLIEST_OUTLIER_START, HALF_HOUR_LATER_START_TIME, TEST_CYCLE_DAY)),
                        new ConcurrencySliceAsList(List.of(earliestOutlier, halfHourLaterEarlyOutlier), new GenericCycleSlice(HALF_HOUR_LATER_START_TIME, EARLIEST_OUTLIER_END, TEST_CYCLE_DAY)),
                        new ConcurrencySliceAsList(List.of(halfHourLaterEarlyOutlier), new GenericCycleSlice(EARLIEST_OUTLIER_END, HALF_HOUR_LATER_END_OF_EARLY_OUTLIER, TEST_CYCLE_DAY)),
                        new ConcurrencySliceAsList(List.of(halfHourEarlierLaterOutlier), new GenericCycleSlice(HALF_HOUR_EARLIER_START_OF_LATE_OUTLIER, LATEST_OUTLIER_START, TEST_CYCLE_DAY)),
                        new ConcurrencySliceAsList(List.of(halfHourEarlierLaterOutlier, latestOutlier), new GenericCycleSlice(LATEST_OUTLIER_START, HALF_HOUR_EARLIER_END_TIME, TEST_CYCLE_DAY)),
                        new ConcurrencySliceAsList(List.of(latestOutlier), new GenericCycleSlice(HALF_HOUR_EARLIER_END_TIME,LATEST_OUTLIER_END, TEST_CYCLE_DAY))
                ))
        );

        /*
         * Re-testing assertions from no overlap test - for sanity!
         * */
        assertSame(captiveTimeOutliersConcrete.computeCaptiveTimeDelta(internalSlice), Duration.ZERO);
        assertEquals(captiveTimeOutliersConcrete.computeCaptiveTimeDelta(oneHourEarlierStart), Duration.ofHours(1));
        assertEquals(captiveTimeOutliersConcrete.computeCaptiveTimeDelta(oneHourLaterFinish), Duration.ofHours(1));
        assertEquals(captiveTimeOutliersConcrete.computeCaptiveTimeDelta(earliestOutlier), Duration.between(earliestOutlier.getStartTime(), earliestOutlier.getEndTime()));
        assertEquals(captiveTimeOutliersConcrete.computeCaptiveTimeDelta(differentCycleDay), Duration.between(differentCycleDay.getStartTime(), differentCycleDay.getEndTime()));

        /*
        * Testing that overlapping only the most extreme outliers requires the next inner set to be expanded.
        * */
        assertEquals(captiveTimeOutliersConcrete.computeCaptiveTimeDelta(OVERLAPPING_ONLY_THE_EARLIEST_START_REQUIRES_THE_LATER_START_TIME_TO_BE_REPLACED), Duration.between(FIFTEEN_MINUTES_BEFORE_EARLIEST_START, HALF_HOUR_LATER_START_TIME));
        assertEquals(captiveTimeOutliersConcrete.computeCaptiveTimeDelta(OVERLAPPING_ONLY_THE_LATEST_END_TIME_REQUIRES_THE_EARLIER_END_TIME_TO_BE_REPLACED), Duration.between(HALF_HOUR_EARLIER_END_TIME, FIFTEEN_MINUTES_LATER_END_TIME));

    }
   @Test
    void testCaptiveTimeOutliersCreatedViaTheFactory() {
       List<GenericCycleSlice> cycleSliceList = List.of(earliestOutlier, halfHourLaterEarlyOutlier, halfHourEarlierLaterOutlier, latestOutlier);
       CaptiveTimeOutliers captiveTimeOutliers = CaptiveTimeOutliersFactory.create(cycleSliceList);

       /*
         * Re-testing assertions from no overlap test - for sanity!
         * */
        assertSame(captiveTimeOutliers.computeCaptiveTimeDelta(internalSlice), Duration.ZERO);
        assertEquals(captiveTimeOutliers.computeCaptiveTimeDelta(oneHourEarlierStart), Duration.ofHours(1));
        assertEquals(captiveTimeOutliers.computeCaptiveTimeDelta(oneHourLaterFinish), Duration.ofHours(1));
        assertEquals(captiveTimeOutliers.computeCaptiveTimeDelta(earliestOutlier), Duration.between(earliestOutlier.getStartTime(), earliestOutlier.getEndTime()));
        assertEquals(captiveTimeOutliers.computeCaptiveTimeDelta(differentCycleDay), Duration.between(differentCycleDay.getStartTime(), differentCycleDay.getEndTime()));

        /*
        * Testing that overlapping only the most extreme outliers requires the next inner set to be expanded.
        * */
        assertEquals(captiveTimeOutliers.computeCaptiveTimeDelta(OVERLAPPING_ONLY_THE_EARLIEST_START_REQUIRES_THE_LATER_START_TIME_TO_BE_REPLACED), Duration.between(FIFTEEN_MINUTES_BEFORE_EARLIEST_START, HALF_HOUR_LATER_START_TIME));
        assertEquals(captiveTimeOutliers.computeCaptiveTimeDelta(OVERLAPPING_ONLY_THE_LATEST_END_TIME_REQUIRES_THE_EARLIER_END_TIME_TO_BE_REPLACED), Duration.between(HALF_HOUR_EARLIER_END_TIME, FIFTEEN_MINUTES_LATER_END_TIME));

    }

}