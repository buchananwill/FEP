package com.futuredyme.EducationScheduling.DataAnalysis;

import com.futuredyme.EducationScheduling.Boxes.BoxTools.CycleBoxTessellator;
import com.futuredyme.EducationScheduling.Cache.WorkProjectSeriesCache;
import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.*;
import com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.Interfaces.WorkConcurrencySnapshot;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkTaskTypeBandwidthToken;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.EducationScheduling.Boxes.*;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Time.Cycle;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.EducationScheduling.Cache.TimetableQuery;
import com.futuredyme.Algorithms.Tessellation.CanTessellate;
import com.futuredyme.Algorithms.Tessellation.TessellationBox;
import com.futuredyme.Algorithms.Tessellation.TessellationSolver;
import com.futuredyme.Utils.CartesianProduct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Duration;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.futuredyme.Sandbox.CoreTypes.AcademicConstants.*;

public class Benchmark {
    public static final int ARBITRARY_JUDD_CONTACT_TIME_LIMIT = 55;

    private static final Logger logger = LoggerFactory.getLogger(Benchmark.class);


    public static void benchmarkFacultySizeEfficiency(TimetableQuery queryEngine, WorkProjectSeriesCache cycleRegistry) {



        Set<String> nonBenchmarkedSubjects = Set.of(GAMES,
                FORM_PERIOD,
                LEARNING_DEVELOPMENT,
                REGISTRATION,
                CAROUSEL_WORK_TASK_TYPE,
                GENERAL
        );


        ArrayList<TessellationBox<WorkProjectSeriesFactory, CycleWorkerGrouping>> masterTeacherBoxList = new ArrayList<>();

        Map<KnowledgeDomain, Set<WorkProjectSeries>> groupedCycles = cycleRegistry.stream()
                .collect(Collectors.groupingBy(WorkProjectSeries::getKnowledgeDomain, Collectors.toSet()
                        )
                );

        for (KnowledgeDomain key : groupedCycles.keySet()
        ) {



            if (nonBenchmarkedSubjects.contains(key.getName())) continue;

            Set<WorkProjectSeries> nextSubjectSet = groupedCycles.get(key);

            Set<WorkTaskTypeBandwidthToken> tokenSet = new HashSet<>();

            List<WorkProjectSeries> cyclesList = new ArrayList<>(nextSubjectSet);
            List<WorkProjectSeries> workProjectSeriesSet = nextSubjectSet.stream()
                    .filter(lessonCycle -> lessonCycle.getWorkTaskTypeBandwidthToken().getValue() > 0)
                    .toList();
            for (WorkProjectSeries workProjectSeries : workProjectSeriesSet
            ) {
                WorkTaskTypeBandwidthToken workTaskTypeBandwidthToken = workProjectSeries.getWorkTaskTypeBandwidthToken();
                if (!tokenSet.contains(workTaskTypeBandwidthToken)) {
                float requiredTeachersNumber = workTaskTypeBandwidthToken.getValue();
                for (int teacher = 1; teacher < requiredTeachersNumber; teacher++) {
                    cyclesList.add(workProjectSeries.deepCopyThisCycle()); // Was shallow copying causing the duplicate key clash?
                }
                tokenSet.add(workTaskTypeBandwidthToken);
                }
            }
            logger.info("Number of periods in " + cyclesList.size() + " " + key + " cycles: " + cyclesList.stream().mapToInt(WorkProjectSeries::getSize).sum());
            List<CanTessellate<WorkProjectSeriesFactory, CycleWorkerGrouping>> nextUntessellatedList = new ArrayList<>();
            cyclesList.stream().map(CycleTessellatable::new).forEach(nextUntessellatedList::add);
            TessellationSolver<WorkProjectSeriesFactory, CycleWorkerGrouping> myFirstTessellator = new CycleBoxTessellator(queryEngine);
            logger.info("Beginning Tessellation");
            if (myFirstTessellator.solve(nextUntessellatedList, ARBITRARY_JUDD_CONTACT_TIME_LIMIT)) {
                Set<TessellationBox<WorkProjectSeriesFactory, CycleWorkerGrouping>> boxTessellatorSet = myFirstTessellator.getTessellatedItems();
                int numBoxes = boxTessellatorSet.size();
                logger.info("Number of boxes created: " + numBoxes);
                Set<NoOverlapDomainBox> subjectCycleBoxSet = boxTessellatorSet
                        .stream()
                        .map(timetablePeriodTessellationBox -> (NoOverlapDomainBox) timetablePeriodTessellationBox)
                        .collect(Collectors.toSet());
                int numOfPeriods = subjectCycleBoxSet.stream().map(NoOverlapDomainBox::getContents).mapToInt(set -> set.stream().mapToInt(CanTessellate::getSize).sum()).sum();
                logger.info("Number of periods in the box set: " + numOfPeriods);
                logger.info("Ratio periods per box: " + (numOfPeriods / numBoxes));
                logger.info(" ");
                masterTeacherBoxList.addAll(boxTessellatorSet);
            }


        }
            logger.info("Total faculty size: " + masterTeacherBoxList.size());
    }

    public static void peakConcurrencyPerDepartment(WorkConcurrencySnapshot lessonCyclesSnapshot, TimetableQuery timetableQuery) {
        List<KnowledgeDomain> allSubjects = lessonCyclesSnapshot.getAllSubjects();
        Set<CycleSubspan> allPeriods = timetableQuery.getCycleSubspans();
        logger.info("Max concurrency per subject:");
        for (KnowledgeDomain knowledgeDomain : allSubjects) {
            boolean seen = false;
            Integer best = null;
            for (CycleSubspan cycleSubSpan : allPeriods) {
                Integer concurrency = lessonCyclesSnapshot.getConcurrency(knowledgeDomain, cycleSubSpan);
                if (!seen || concurrency.compareTo(best) > 0) {
                    seen = true;
                    best = concurrency;
                }
            }
            Integer maxConcurrency = seen ? best : 0;
            logger.info(knowledgeDomain + " - " + maxConcurrency);
        }
    }

    public static void phaseBenchMarks(Cycle juddCycleConstants) {
        // Further Testing on Phase Calculations
        TimetableQuery timetableQuery = new TimetableQuery(juddCycleConstants);
        Map<CycleSubspan, Double> phaseMap = timetableQuery.getCycleSubspans()
                .stream()
                .collect(Collectors.toMap(
                        Function.identity(),
                        timetableQuery::getPhase
                ));

        timetableQuery.getCycleSubspans().stream().sorted().forEach(timetablePeriod -> logger.debug(timetablePeriod + " has phase: " + phaseMap.get(timetablePeriod)));
        CartesianProduct<CycleSubspan> timetablePeriodCartesianProduct = new CartesianProduct<>(List.of(timetableQuery.getCycleSubspans().stream().sorted().toList(), timetableQuery.getCycleSubspans().stream().sorted().toList()));
        while (timetablePeriodCartesianProduct.hasNextList()) {
            List<CycleSubspan> nextList = timetablePeriodCartesianProduct.getNextList();
            CycleSubspan period1 = nextList.get(0);
            CycleSubspan period2 = nextList.get(1);
            if (timetableQuery.getPhaseDifference(period1, period2) > 0.5)
                logger.debug("Phase difference greater than 0.5: " + period1 + period2);
        }
    }

    public static void moreProximityBenchMarking(Cycle juddCycleConstants) {
        List<CycleSubspan> list = juddCycleConstants.stream().toList();

        CartesianProduct<CycleSubspan> timetablePeriodCartesianProduct = new CartesianProduct<>(List.of(list, list));

        TimetableQuery timetableQuery = new TimetableQuery(juddCycleConstants);

        while (timetablePeriodCartesianProduct.hasNextList()) {
            List<CycleSubspan> nextList = timetablePeriodCartesianProduct.getNextList();
            CycleSubspan cycleSubspan1 = nextList.get(0);
            CycleSubspan cycleSubspan2 = nextList.get(1);
            boolean violation = timetableQuery.proximityViolation(cycleSubspan1, cycleSubspan2, Duration.ofHours(12));
            if (cycleSubspan1.getZeroIndexedCycleDay() == (cycleSubspan2.getZeroIndexedCycleDay()) &&
                    !violation) {
                logger.debug("Violation? " + cycleSubspan1 + cycleSubspan2 + violation);
                timetableQuery.proximityViolation(cycleSubspan1, cycleSubspan2, Duration.ofHours(12));
            }
        }
    }
}
