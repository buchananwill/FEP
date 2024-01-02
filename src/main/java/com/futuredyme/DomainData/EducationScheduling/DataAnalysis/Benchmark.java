package com.futuredyme.DomainData.EducationScheduling.DataAnalysis;

import com.futuredyme.DomainData.EducationScheduling.Cycle.CycleWorkerGrouping;
import com.futuredyme.DomainData.EducationScheduling.Cycle.KnowledgeDomainBandwidthToken;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.DomainData.EducationScheduling.Boxes.*;
import com.futuredyme.GenericData.ServiceScheduling.ServiceProductSeries;
import com.futuredyme.DomainData.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.DomainData.EducationScheduling.Cycle.ServiceProductCycleCache;
import com.futuredyme.DomainData.EducationScheduling.Cycle.SubjectConcurrencySnapshot;
import com.futuredyme.GenericData.Scheduling.Models.Cycle;
import com.futuredyme.GenericData.Scheduling.Models.CycleSubspan;
import com.futuredyme.GenericData.Scheduling.Functions.TimetableQuery;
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


    public static void benchmarkFacultySizeEfficiency(TimetableQuery queryEngine, ServiceProductCycleCache cycleRegistry) {

        Set<String> nonBenchmarkedSubjects = Set.of(GAMES,
                FORM_PERIOD,
                LEARNING_DEVELOPMENT,
                REGISTRATION,
                CAROUSEL_SERVICE_PRODUCT_TYPE,
                GENERAL
        );


        ArrayList<TessellationBox<CycleFactory, CycleWorkerGrouping>> masterTeacherBoxList = new ArrayList<>();

        Map<KnowledgeDomain, Set<ServiceProductSeries>> groupedCycles = cycleRegistry.stream()
                .collect(Collectors.groupingBy(ServiceProductSeries::getSubject, Collectors.toSet()
                        )
                );

        for (KnowledgeDomain key : groupedCycles.keySet()
        ) {



            if (nonBenchmarkedSubjects.contains(key.getName())) continue;

            Set<ServiceProductSeries> nextSubjectSet = groupedCycles.get(key);

            Set<KnowledgeDomainBandwidthToken> tokenSet = new HashSet<>();

            List<ServiceProductSeries> cyclesList = new ArrayList<>(nextSubjectSet);
            List<ServiceProductSeries> serviceProductSeries = nextSubjectSet.stream()
                    .filter(lessonCycle -> lessonCycle.getKnowledgeDomainBandwidthToken().getValue() > 0)
                    .toList();
            for (ServiceProductSeries serviceProductSeries : serviceProductSeries
            ) {
                KnowledgeDomainBandwidthToken knowledgeDomainBandwidthToken = serviceProductSeries.getKnowledgeDomainBandwidthToken();
                if (!tokenSet.contains(knowledgeDomainBandwidthToken)) {
                float requiredTeachersNumber = knowledgeDomainBandwidthToken.getValue();
                for (int teacher = 1; teacher < requiredTeachersNumber; teacher++) {
                    cyclesList.add(serviceProductSeries.shallowCopyThisCycle());
                }
                tokenSet.add(knowledgeDomainBandwidthToken);
                }
            }
            logger.info("Number of periods in " + cyclesList.size() + " " + key + " cycles: " + cyclesList.stream().mapToInt(ServiceProductSeries::getSize).sum());
            List<CanTessellate<CycleFactory, CycleWorkerGrouping>> nextUntessellatedList = new ArrayList<>(cyclesList);
            TessellationSolver<CycleFactory, CycleWorkerGrouping> myFirstTessellator = new CycleBoxTessellator(queryEngine);
            logger.info("Beginning Tessellation");
            if (myFirstTessellator.solve(nextUntessellatedList, ARBITRARY_JUDD_CONTACT_TIME_LIMIT)) {
                Set<TessellationBox<CycleFactory, CycleWorkerGrouping>> boxTessellatorSet = myFirstTessellator.getTessellatedItems();
                int numBoxes = boxTessellatorSet.size();
                logger.info("Number of boxes created: " + numBoxes);
                Set<MultiLayerCycleBox> subjectCycleBoxSet = boxTessellatorSet
                        .stream()
                        .map(timetablePeriodTessellationBox -> (MultiLayerCycleBox) timetablePeriodTessellationBox)
                        .collect(Collectors.toSet());
                int numOfPeriods = subjectCycleBoxSet.stream().map(MultiLayerCycleBox::getContents).mapToInt(set -> set.stream().mapToInt(CanTessellate::getSize).sum()).sum();
                logger.info("Number of periods in the box set: " + numOfPeriods);
                logger.info("Ratio periods per box: " + (numOfPeriods / numBoxes));
                logger.info(" ");
                masterTeacherBoxList.addAll(boxTessellatorSet);
            }


        }
            logger.info("Total faculty size: " + masterTeacherBoxList.size());
    }

    public static void peakConcurrencyPerDepartment(SubjectConcurrencySnapshot lessonCyclesSnapshot, TimetableQuery timetableQuery) {
        List<KnowledgeDomain> allSubjects = lessonCyclesSnapshot.getAllSubjects();
        Set<CycleSubspan> allPeriods = timetableQuery.getAllPeriods();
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
        Map<CycleSubspan, Double> phaseMap = timetableQuery.getAllPeriods()
                .stream()
                .collect(Collectors.toMap(
                        Function.identity(),
                        timetableQuery::getPhase
                ));

        timetableQuery.getAllPeriods().stream().sorted().forEach(timetablePeriod -> System.out.println(timetablePeriod + " has phase: " + phaseMap.get(timetablePeriod)));
        CartesianProduct<CycleSubspan> timetablePeriodCartesianProduct = new CartesianProduct<>(List.of(timetableQuery.getAllPeriods().stream().sorted().toList(), timetableQuery.getAllPeriods().stream().sorted().toList()));
        while (timetablePeriodCartesianProduct.hasNextList()) {
            List<CycleSubspan> nextList = timetablePeriodCartesianProduct.getNextList();
            CycleSubspan period1 = nextList.get(0);
            CycleSubspan period2 = nextList.get(1);
            if (timetableQuery.getPhaseDifference(period1, period2) > 0.5)
                System.out.println("Phase difference greater than 0.5: " + period1 + period2);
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
                System.out.println("Violation? " + cycleSubspan1 + cycleSubspan2 + violation);
                timetableQuery.proximityViolation(cycleSubspan1, cycleSubspan2, Duration.ofHours(12));
            }
        }
    }
}
